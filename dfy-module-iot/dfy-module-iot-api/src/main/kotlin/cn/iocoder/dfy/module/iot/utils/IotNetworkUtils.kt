package cn.iocoder.dfy.module.iot.spray.utils

import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetClientOptions
import io.vertx.core.net.NetServer
import io.vertx.core.net.NetServerOptions
import io.vertx.core.net.NetSocket
import io.vertx.kotlin.coroutines.await
import io.vertx.kotlin.coroutines.coAwait
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import org.apache.commons.net.util.SubnetUtils
import org.slf4j.LoggerFactory
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.regex.Pattern

/**
 * IoT网络工具类
 *
 * 提供网络扫描、设备发现、连接管理、协议检测等核心功能，支持主动扫描和被动监听两种模式，
 * 适用于IoT场景下的设备管理与网络监控。
 *
 * @author lwc
 * @date 2025-07-05
 */
class IotNetworkUtils(private val vertx: Vertx, config: NetworkUtilsConfig = NetworkUtilsConfig()) {

    /** 日志对象 */
    private val logger = LoggerFactory.getLogger(IotNetworkUtils::class.java)

    /** 配置信息，通过拷贝确保不可变 */
    private val configOptions: NetworkUtilsConfig = config.copy()

    /**
     * 已发现设备缓存
     * 键：设备IP地址（String），值：设备详细信息（DeviceInfo）
     * 使用ConcurrentHashMap保证多线程环境下的线程安全
     */
    private val discoveredDevices = ConcurrentHashMap<String, DeviceInfo>()

    /**
     * 活动服务器缓存
     * 键：监听端口（Int），值：Vert.x TCP服务器实例（NetServer）
     * 用于管理被动扫描模式下的服务器生命周期
     */
    private val activeServers = ConcurrentHashMap<Int, NetServer>()

    /**
     * 扫描任务缓存
     * 键：扫描任务ID（String），值：协程任务（Job）
     * 用于追踪和取消进行中的扫描任务
     */
    private val scanJobs = ConcurrentHashMap<String, Job>()

    /** 设备状态监控任务，用于定期刷新设备在线状态 */
    private var monitoringJob: Job? = null

    /** 设备清理任务，用于定期移除过期设备记录 */
    private var cleanupJob: Job? = null

    /** 设备状态刷新锁，防止并发刷新导致的数据不一致 */
    private val refreshLock = Mutex()

    /** 协议探测器列表，用于检测设备支持的应用层协议 */
    private val protocolDetectors = mutableListOf<ProtocolDetector>()

    /** 定时任务调度器，用于执行周期性任务（如设备清理） */
    private val scheduler: ScheduledExecutorService = Executors.newScheduledThreadPool(1)

    /** 初始化状态标记，确保核心资源只初始化一次 */
    private val initialized = AtomicBoolean(false)

    /**
     * 初始化块：执行类加载时的初始化操作
     * 注册默认协议探测器并启动设备清理任务
     */
    init {
        // 注册默认协议探测器（HTTP、MQTT、Modbus-TCP等）
        registerDefaultProtocolDetectors()

        // 根据配置启动设备清理任务
        if (configOptions.enableDeviceCleanup) {
            startDeviceCleanupTask()
        }
    }

    /**
     * 解析CIDR表示法的IP地址范围
     *
     * @param cidr CIDR格式的网段表示，如"192.168.1.0/24"
     * @return 该网段内的所有有效主机IP地址列表（不包含网段地址和广播地址）
     * @throws IllegalArgumentException 如果CIDR格式不正确
     */
    fun parseCIDR(cidr: String): List<String> {
        try {
            val subnetUtils = SubnetUtils(cidr)
            // 配置为不包含网络地址和广播地址，仅返回可用主机地址
            subnetUtils.isInclusiveHostCount = false
            return subnetUtils.info.allAddresses.toList()
        } catch (e: Exception) {
            logger.error("解析CIDR表示法失败: $cidr", e)
            throw IllegalArgumentException("无效的CIDR格式: $cidr", e)
        }
    }

    /**
     * 检查指定IP和端口是否可连接
     *
     * @param ip 目标IP地址
     * @param port 目标端口
     * @param timeout 连接超时时间(毫秒)
     * @return 如果可连接返回true，否则返回false
     * @throws IllegalArgumentException 如果IP地址格式无效或端口无效
     */
    suspend fun isPortOpen(ip: String, port: Int, timeout: Int): Boolean = withContext(Dispatchers.IO) {
        // 校验IP地址格式
        if (!isValidIpAddress(ip)) {
            throw IllegalArgumentException("无效的IP地址格式: $ip")
        }

        // 校验端口范围（1-65535）
        if (port < 1 || port > 65535) {
            throw IllegalArgumentException("端口号必须在1-65535范围内: $port")
        }
        try {
            // 配置TCP客户端参数
            val options = NetClientOptions()
                .setConnectTimeout(timeout) // 连接超时时间
                .setReconnectAttempts(0)   // 禁用自动重连

            val client = vertx.createNetClient(options)
            try {
                // 尝试连接目标端口
                client.connect(port, ip).await()
                logger.debug("端口开放: $ip:$port")
                return@withContext true
            } catch (e: Exception) {
                // 连接失败视为端口关闭
                logger.debug("端口关闭或无法连接: $ip:$port")
                return@withContext false
            } finally {
                // 确保客户端资源释放
                client.close()
            }
        } catch (e: Exception) {
            logger.error("检查端口时发生错误: $ip:$port", e)
            return@withContext false
        }
    }

    /**
     * 检查主机是否可ping通
     *
     * @param ip 目标IP地址
     * @param timeout 超时时间(毫秒)
     * @return 如果可ping通返回true，否则返回false
     * @throws IllegalArgumentException 如果IP地址格式无效
     */
    suspend fun isPingable(ip: String, timeout: Int): Boolean = withContext(Dispatchers.IO) {
        // 校验IP地址格式
        if (!isValidIpAddress(ip)) {
            throw IllegalArgumentException("无效的IP地址格式: $ip")
        }
        try {
            // 检查是否为特殊地址（网段地址或广播地址），跳过ping操作
            if (isSpecialAddress(ip)) {
                logger.debug("跳过特殊地址 $ip 的ping操作")
                return@withContext false
            }

            // 执行ping操作
            val address = InetAddress.getByName(ip)
            val result = address.isReachable(timeout)
            logger.debug("Ping $ip: ${if (result) "成功" else "失败"}")
            return@withContext result
        } catch (e: Exception) {
            logger.error("Ping $ip 时发生错误", e)
            return@withContext false
        }
    }

    /**
     * 判断是否为特殊地址（网段地址或广播地址）
     *
     * @param ip IP地址
     * @return 如果是特殊地址返回true，否则返回false
     */
    private fun isSpecialAddress(ip: String): Boolean {
        // 检查是否以.0结尾（可能是网段地址）
        if (ip.endsWith(".0")) {
            return true
        }

        // 检查是否以.255结尾（可能是广播地址）
        if (ip.endsWith(".255")) {
            return true
        }

        return false
    }

    /**
     * 验证IP地址格式是否有效
     *
     * @param ip 要验证的IP地址
     * @return 如果是有效的IPv4地址返回true，否则返回false
     */
    fun isValidIpAddress(ip: String): Boolean {
        if (ip.isBlank()) {
            return false
        }

        // IPv4地址正则表达式：匹配xxx.xxx.xxx.xxx格式，每个段0-255
        val pattern = Pattern.compile(
            "^(([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])\\.){3}([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])$"
        )
        return pattern.matcher(ip).matches()
    }

    /**
     * 验证CIDR格式是否有效
     *
     * @param cidr CIDR格式的网段表示，如"192.168.1.0/24"
     * @return 如果是有效的CIDR格式返回true，否则返回false
     */
    fun isValidCIDR(cidr: String): Boolean {
        if (cidr.isBlank()) {
            return false
        }

        // 分割CIDR为IP和前缀部分
        val parts = cidr.split("/")
        if (parts.size != 2) {
            return false
        }

        val ip = parts[0]
        val prefix: Int

        try {
            prefix = parts[1].toInt()
        } catch (e: NumberFormatException) {
            return false
        }

        // 验证IP部分有效性
        if (!isValidIpAddress(ip)) {
            return false
        }

        // 验证前缀长度（0-32）
        return prefix in 0..32
    }

    /**
     * 验证端口或端口范围是否有效，并返回去重后的端口列表
     *
     * @param portInput 端口输入，可以是单个端口(如"80")、多个端口(如"80,443,8080")或端口范围(如"8080-8090")
     * @return 验证通过的端口列表（去重）
     * @throws IllegalArgumentException 如果端口格式无效或端口值超出范围
     */
    fun validatePorts(portInput: String): List<Int> {
        if (portInput.isBlank()) {
            throw IllegalArgumentException("端口输入不能为空")
        }
        // 使用LinkedHashSet保证顺序并自动去重
        val result = LinkedHashSet<Int>()
        val portSegments = portInput.split(",").map { it.trim() }

        for (segment in portSegments) {
            if (segment.isEmpty()) {
                throw IllegalArgumentException("端口段不能为空（可能存在多余逗号）")
            }

            if (segment.contains("-")) {
                // 处理端口范围（如8080-8090）
                val rangeParts = segment.split("-").map { it.trim() }
                if (rangeParts.size != 2 || rangeParts.any { it.isEmpty() }) {
                    throw IllegalArgumentException("无效的端口范围格式: $segment，正确格式为'起始端口-结束端口'")
                }

                val startPort = rangeParts[0].toIntOrNull()
                    ?: throw IllegalArgumentException("无效的起始端口: ${rangeParts[0]}")
                val endPort = rangeParts[1].toIntOrNull()
                    ?: throw IllegalArgumentException("无效的结束端口: ${rangeParts[1]}")

                // 校验端口范围有效性
                if (startPort !in 1..65535) {
                    throw IllegalArgumentException("起始端口超出有效范围(1-65535): $startPort")
                }
                if (endPort !in 1..65535) {
                    throw IllegalArgumentException("结束端口超出有效范围(1-65535): $endPort")
                }
                if (startPort > endPort) {
                    throw IllegalArgumentException("起始端口($startPort)不能大于结束端口($endPort)")
                }

                // 限制最大端口数量（防止范围过大导致性能问题）
                val portCount = endPort - startPort + 1
                if (portCount > 1000) {
                    throw IllegalArgumentException("端口范围过大（最多支持1000个端口）: $segment")
                }

                // 添加范围内的端口（已去重）
                for (port in startPort..endPort) {
                    result.add(port)
                }
            } else {
                // 处理单个端口
                val port = segment.toIntOrNull()
                    ?: throw IllegalArgumentException("无效的端口号: $segment")

                if (port !in 1..65535) {
                    throw IllegalArgumentException("端口号超出有效范围(1-65535): $port")
                }

                result.add(port)
            }
        }

        if (result.isEmpty()) {
            throw IllegalArgumentException("未找到有效的端口")
        }
        return result.toList()
    }

    /**
     * 验证端口列表是否有效
     *
     * @param ports 要验证的端口列表
     * @throws IllegalArgumentException 如果端口列表为空或包含无效端口
     */
    fun validatePortList(ports: List<Int>) {
        if (ports.isEmpty()) {
            throw IllegalArgumentException("端口列表不能为空")
        }

        ports.forEach { port ->
            if (port < 1 || port > 65535) {
                throw IllegalArgumentException("无效的端口号: $port，端口号必须在1-65535范围内")
            }
        }
    }

    /**
     * 主动扫描网段内的设备
     *
     * @param cidr CIDR格式的网段表示，如"192.168.1.0/24"
     * @param ports 要扫描的端口列表
     * @param timeout 连接超时时间(毫秒)
     * @param threads 扫描线程数
     * @param scanRateLimit 每秒最大扫描IP数，用于限制扫描速率
     * @param callback 发现设备时的回调函数
     * @return 扫描任务ID，可用于取消扫描
     * @throws NetworkException 如果参数无效或扫描过程中出错
     */
    suspend fun scanNetwork(
        cidr: String,
        ports: List<Int>,
        timeout: Int = configOptions.scanTimeoutMs.toInt(),
        threads: Int = configOptions.scanThreads,
        scanRateLimit: Int = configOptions.scanRateLimit,
        callback: suspend (DeviceInfo, ScanStatus) -> Unit
    ): String = coroutineScope {
        try {
            // 验证输入参数有效性
            validatePortList(ports)

            if (threads < 1) {
                throw NetworkException(ErrorCode.INVALID_PARAMETER, "线程数必须大于0")
            }

            if (timeout <= 0) {
                throw NetworkException(ErrorCode.INVALID_PARAMETER, "超时时间必须大于0")
            }

            if (!isValidCIDR(cidr)) {
                throw NetworkException(ErrorCode.INVALID_PARAMETER, "无效的CIDR格式: $cidr")
            }

            // 生成唯一扫描任务ID
            val scanId = "scan-${System.currentTimeMillis()}-${(Math.random() * 1000).toInt()}"

            // 创建扫描统计对象
            val scanStats = ScanStatistics()

            // 解析CIDR获取IP地址列表
            val ipAddresses = parseCIDR(cidr)
            val counter = AtomicInteger(0)
            val total = ipAddresses.size

            logger.info("开始扫描网段 $cidr (${ipAddresses.size} 个IP地址), 任务ID: $scanId")

            // 创建扫描主任务
            val job = launch(Dispatchers.IO) {
                try {
                    // 使用信号量限制并发扫描线程数
                    val semaphore = kotlinx.coroutines.sync.Semaphore(threads)

                    // 创建速率限制器，控制扫描频率
                    val rateLimiter = RateLimiter(scanRateLimit)

                    // 获取本地MAC地址映射，用于快速查找
                    val localMacAddresses = getLocalMacAddresses()

                    // 记录扫描开始时间
                    val startTime = System.currentTimeMillis()

                    // 创建子任务列表
                    val scanJobs = mutableListOf<Job>()

                    for (ip in ipAddresses) {
                        // 检查任务是否被取消
                        ensureActive()

                        // 应用速率限制
                        rateLimiter.acquire()

                        // 为每个IP创建扫描子任务
                        val job = launch {
                            semaphore.withPermit {
                                try {
                                    // 检查设备是否已在缓存中且最近扫描过
                                    val cachedDevice = discoveredDevices[ip]
                                    if (cachedDevice != null &&
                                        System.currentTimeMillis() - cachedDevice.lastScanTime < configOptions.deviceCacheTtlMs &&
                                        cachedDevice.status == DeviceStatus.OFFLINE) {
                                        // 如果设备最近被确认为离线，跳过扫描
                                        scanStats.incrementSkipped()
                                        val processed = counter.incrementAndGet()
                                        updateScanProgress(processed, total, scanStats, startTime, scanId, callback)
                                        return@withPermit
                                    }

                                    // 首先检查是否可ping通
                                    val pingable = isPingable(ip, timeout)

                                    if (pingable) {
                                        // 检查指定端口
                                        val openPorts = mutableListOf<Int>()

                                        for (port in ports) {
                                            // 检查任务是否被取消
                                            ensureActive()

                                            // 端口扫描之间添加小延迟，避免触发防护机制
                                            delay(configOptions.portScanDelayMs)

                                            if (isPortOpen(ip, port, timeout)) {
                                                openPorts.add(port)
                                            }
                                        }

                                        if (openPorts.isNotEmpty()) {
                                            // 创建或更新设备信息
                                            val existingDevice = discoveredDevices[ip]
                                            val deviceInfo = existingDevice?.copy(
                                                openPorts = openPorts,
                                                status = DeviceStatus.ONLINE,
                                                lastScanTime = System.currentTimeMillis()
                                            ) ?: DeviceInfo(
                                                ip = ip,
                                                openPorts = openPorts,
                                                status = DeviceStatus.ONLINE,
                                                discoveryTime = System.currentTimeMillis(),
                                                lastScanTime = System.currentTimeMillis()
                                            )

                                            // 尝试获取MAC地址
                                            if (deviceInfo.macAddress == null) {
                                                // 首先检查本地缓存
                                                val localMac = localMacAddresses[ip]
                                                if (localMac != null) {
                                                    deviceInfo.macAddress = localMac
                                                } else {
                                                    // 尝试通过ARP获取
                                                    val macAddress = getMacAddress(ip)
                                                    if (macAddress != null) {
                                                        deviceInfo.macAddress = macAddress
                                                    }
                                                }
                                            }

                                            // 尝试检测设备协议
                                            if (configOptions.autoDetectProtocol && deviceInfo.protocol == null) {
                                                for (port in openPorts) {
                                                    val protocol = detectProtocol(ip, port, timeout)
                                                    if (protocol != null) {
                                                        deviceInfo.protocol = protocol
                                                        break
                                                    }
                                                }
                                            }

                                            // 保存设备信息到缓存
                                            discoveredDevices[ip] = deviceInfo

                                            // 更新统计信息
                                            scanStats.incrementSuccess()

                                            // 调用回调函数
                                            callback(deviceInfo, ScanStatus(
                                                scanId = scanId,
                                                progress = counter.get() * 100 / total,
                                                statistics = scanStats,
                                                isCompleted = false
                                            ))

                                            logger.info("发现设备: $ip, 开放端口: $openPorts")
                                        } else {
                                            // 更新设备为离线状态
                                            updateDeviceOfflineStatus(ip)
                                            scanStats.incrementFailed()
                                        }
                                    } else {
                                        // 更新设备为离线状态
                                        updateDeviceOfflineStatus(ip)
                                        scanStats.incrementFailed()
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    logger.error("扫描IP $ip 时发生错误", e)
                                    scanStats.incrementError()
                                } finally {
                                    val processed = counter.incrementAndGet()
                                    updateScanProgress(processed, total, scanStats, startTime, scanId, callback)
                                }
                            }
                        }
                        scanJobs.add(job)
                    }

                    // 等待所有扫描任务完成
                    scanJobs.forEach { it.join() }

                    // 扫描完成
                    val duration = System.currentTimeMillis() - startTime
                    logger.info("网段扫描完成，共发现 ${scanStats.successCount} 个设备，耗时 ${duration}ms")

                    // 最终回调
                    callback(DeviceInfo(
                        ip = "0.0.0.0",
                        openPorts = emptyList<Int>()
                    ), ScanStatus(
                        scanId = scanId,
                        progress = 100,
                        statistics = scanStats,
                        isCompleted = true,
                        completionTime = System.currentTimeMillis(),
                        duration = duration
                    ))
                } catch (e: CancellationException) {
                    logger.info("扫描任务 $scanId 已取消")
                    throw e
                } catch (e: Exception) {
                    logger.error("扫描任务 $scanId 执行过程中发生错误", e)
                    throw NetworkException(ErrorCode.SCAN_ERROR, "扫描执行失败: ${e.message}", e)
                } finally {
                    // 从活动任务中移除
                    scanJobs.remove(scanId)
                }
            }

            // 保存任务引用
            scanJobs[scanId] = job

            return@coroutineScope scanId
        } catch (e: NetworkException) {
            throw e
        } catch (e: Exception) {
            throw NetworkException(ErrorCode.UNEXPECTED_ERROR, "扫描网段时发生意外错误: ${e.message}", e)
        }
    }

    /**
     * 更新扫描进度并调用回调
     */
    private suspend fun updateScanProgress(
        processed: Int,
        total: Int,
        stats: ScanStatistics,
        startTime: Long,
        scanId: String,
        callback: suspend (DeviceInfo, ScanStatus) -> Unit
    ) {
        val progress = processed * 100 / total
        val currentTime = System.currentTimeMillis()
        val elapsedTime = currentTime - startTime

        // 计算预估剩余时间
        val remainingTime = if (processed > 0) {
            (elapsedTime * (total - processed) / processed)
        } else {
            0L
        }

        // 每10%进度或每30秒更新一次日志（避免日志刷屏）
        if (processed % (total / 10) == 0 || processed == total ||
            (processed > 0 && currentTime - stats.lastLogTime > 30000)) {
            logger.info("扫描进度: $processed/$total (${progress}%), 成功: ${stats.successCount}, " +
                    "失败: ${stats.failedCount}, 跳过: ${stats.skippedCount}, 错误: ${stats.errorCount}, " +
                    "已用时间: ${elapsedTime}ms, 预计剩余: ${remainingTime}ms")
            stats.lastLogTime = currentTime
        }

        // 每5%进度更新一次回调（平衡实时性和性能）
        if (processed % (total / 20 + 1) == 0 || processed == total) {
            callback(DeviceInfo(
                ip = "0.0.0.0",
                openPorts = emptyList<Int>()
            ), ScanStatus(
                scanId = scanId,
                progress = progress,
                statistics = stats,
                isCompleted = processed == total,
                elapsedTime = elapsedTime,
                estimatedRemainingTime = remainingTime
            ))
        }
    }

    /**
     * 更新设备为离线状态
     */
    private fun updateDeviceOfflineStatus(ip: String) {
        val device = discoveredDevices[ip]
        if (device != null) {
            device.status = DeviceStatus.OFFLINE
            device.lastScanTime = System.currentTimeMillis()
            discoveredDevices[ip] = device
        }
    }

    /**
     * 取消扫描任务
     *
     * @param scanId 扫描任务ID
     * @return 是否成功取消
     */
    fun cancelScan(scanId: String): Boolean {
        val job = scanJobs[scanId]
        if (job != null && job.isActive) {
            job.cancel()
            scanJobs.remove(scanId)
            logger.info("已取消扫描任务: $scanId")
            return true
        }
        return false
    }

    /**
     * 连接到指定设备并发送测试消息
     *
     * @param ip 设备IP地址
     * @param port 设备端口
     * @param message 要发送的测试消息
     * @param timeout 连接超时时间(毫秒)
     * @return 设备响应的消息
     * @throws IllegalArgumentException 如果IP地址格式无效或端口无效
     * @throws Exception 如果连接或通信失败
     */
    suspend fun testDeviceConnection(
        ip: String,
        port: Int,
        message: ByteArray,
        timeout: Int = configOptions.scanTimeoutMs.toInt()
    ): ByteArray = withContext(Dispatchers.IO) {
        if (!isValidIpAddress(ip)) {
            throw IllegalArgumentException("无效的IP地址格式: $ip")
        }

        // 验证端口有效性
        if (port < 1 || port > 65535) {
            throw IllegalArgumentException("端口号必须在1-65535范围内: $port")
        }
        val options = NetClientOptions()
            .setConnectTimeout(timeout)
            .setReconnectAttempts(0)

        val client = vertx.createNetClient(options)
        try {
            val socket = client.connect(port, ip).await()

            // 创建一个Deferred来接收响应
            val response = CompletableDeferred<ByteArray>()

            // 设置消息处理器
            socket.handler { buffer ->
                response.complete(buffer.bytes)
            }

            // 设置异常处理器
            socket.exceptionHandler { e ->
                response.completeExceptionally(e)
            }

            // 设置关闭处理器
            socket.closeHandler {
                if (!response.isCompleted) {
                    response.complete(ByteArray(0))
                }
            }

            // 发送消息
            socket.write(Buffer.buffer(message))

            // 等待响应或超时
            try {
                withTimeout(timeout.toLong()) {
                    response.await()
                }
            } catch (e: TimeoutCancellationException) {
                throw Exception("等待设备响应超时")
            } finally {
                socket.close()
            }
        } finally {
            client.close()
        }
    }

    /**
     * 启动被动扫描模式，监听指定端口等待客户端连接
     *
     * @param port 监听的端口
     * @param host 监听的主机地址，默认为"0.0.0.0"(所有网卡)
     * @param callback 当有新客户端连接时的回调函数
     * @return 返回服务器ID，可用于后续停止服务器
     * @throws NetworkException 如果参数无效或服务器启动失败
     */
    suspend fun startPassiveScan(
        port: Int,
        host: String = "0.0.0.0",
        callback: suspend (DeviceInfo, NetSocket) -> Unit
    ): String = withContext(Dispatchers.IO) {
        try {
            // 验证端口有效性
            if (port < 1 || port > 65535) {
                throw NetworkException(ErrorCode.INVALID_PARAMETER, "端口号必须在1-65535范围内: $port")
            }

            // 验证主机地址格式
            if (host != "0.0.0.0" && host != "::" && !isValidIpAddress(host)) {
                throw NetworkException(ErrorCode.INVALID_PARAMETER, "无效的主机地址格式: $host")
            }

            // 检查端口是否已被占用
            if (activeServers.containsKey(port)) {
                // 尝试先停止已存在的服务器
                try {
                    logger.info("端口 $port 已被占用，尝试先停止现有服务器")
                    stopPassiveScan(port)
                } catch (e: Exception) {
                    logger.error("停止现有服务器失败", e)
                    throw NetworkException(ErrorCode.SERVER_ALREADY_RUNNING, "端口 $port 已被占用且无法停止")
                }
            }

            val serverId = "passive-scan-$port"
            // 创建服务器专用协程作用域，确保服务器关闭时能取消所有子任务
            val serverScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

            try {
                // 创建服务器时启用端口复用选项
                val serverOptions = NetServerOptions()
                    .setReuseAddress(true)  // 允许端口复用
                    .setReusePort(true)     // 允许多个进程绑定同一端口
                    .setTcpNoDelay(true)    // 禁用Nagle算法，提高实时性
                    .setTcpKeepAlive(true)  // 保持连接活跃

                val server = vertx.createNetServer(serverOptions)


                // 设置连接处理器：处理新客户端连接
                server.connectHandler { socket ->
                    val remoteAddress = socket.remoteAddress()
                    val ip = remoteAddress.host()
                    val clientPort = remoteAddress.port()

                    logger.info("新客户端连接: $ip:$clientPort")

                    // 检查设备是否已存在
                    val existingDevice = discoveredDevices[ip]
                    val deviceInfo = existingDevice?.copy(
                        openPorts = existingDevice.openPorts + clientPort,
                        status = DeviceStatus.ONLINE,
                        lastScanTime = System.currentTimeMillis()
                    ) ?: DeviceInfo(
                        ip = ip,
                        openPorts = listOf(clientPort),
                        status = DeviceStatus.ONLINE,
                        discoveryTime = System.currentTimeMillis(),
                        connectionType = ConnectionType.PASSIVE
                    )

                    // 尝试获取MAC地址
                    if (deviceInfo.macAddress == null) {
                        try {
                            val macAddress = getMacAddress(ip)
                            if (macAddress != null) {
                                deviceInfo.macAddress = macAddress
                            }
                        } catch (e: Exception) {
                            logger.debug("获取MAC地址失败: $ip", e)
                        }
                    }

                    // 添加标签标识被动发现的设备
                    deviceInfo.tags.add("passive")

                    // 保存设备信息
                    discoveredDevices[ip] = deviceInfo

                    // 立即发送欢迎消息，确认连接已建立
                    socket.write(Buffer.buffer("欢迎连接到被动扫描服务器"))

                    // 在协程中调用回调，使用serverScope而不是GlobalScope
                    serverScope.launch {
                        try {
                            logger.info("调用回调处理连接: $ip:$clientPort")
                            callback(deviceInfo, socket)
                        } catch (e: Exception) {
                            logger.error("处理客户端连接时发生错误", e)
                        }
                    }

                    // 设置异常处理器
                    socket.exceptionHandler { e ->
                        logger.error("客户端连接异常: $ip:$clientPort", e)
                    }

                    // 设置关闭处理器
                    socket.closeHandler {
                        logger.info("客户端断开连接: $ip:$clientPort")
                        deviceInfo.status = DeviceStatus.OFFLINE
                        deviceInfo.lastStatusChangeTime = System.currentTimeMillis()
                    }
                }

                // 设置服务器异常处理器
                server.exceptionHandler { e ->
                    logger.error("被动扫描服务器异常，端口: $port", e)
                }

                // 保存服务器实例（在启动前保存，确保可以在失败时清理）
                activeServers[port] = server

                // 启动服务器
                logger.info("正在启动被动扫描服务器，监听 $host:$port")
                server.listen(port, host).coAwait()
                logger.info("被动扫描服务器启动成功，监听 $host:$port")

                return@withContext serverId
            } catch (e: Exception) {
                // 发生异常时移除服务器实例
                activeServers.remove(port)
                logger.error("启动被动扫描服务器失败", e)
                throw NetworkException(ErrorCode.CONNECTION_ERROR, "启动被动扫描服务器失败: ${e.message}", e)
            }
        } catch (e: NetworkException) {
            throw e
        } catch (e: Exception) {
            throw NetworkException(ErrorCode.UNEXPECTED_ERROR, "启动被动扫描时发生意外错误: ${e.message}", e)
        }
    }

    /**
     * 停止被动扫描服务器
     *
     * @param port 要停止的服务器端口
     * @throws NetworkException 如果指定端口的服务器不存在或停止失败
     */
    suspend fun stopPassiveScan(port: Int): Unit = withContext(Dispatchers.IO) {
        try {
            val server = activeServers.remove(port)
                ?: throw NetworkException(ErrorCode.SERVER_NOT_FOUND, "未找到端口 $port 上运行的被动扫描服务器")

            try {
                server.close().coAwait()
                logger.info("被动扫描服务器已停止，端口: $port")
            } catch (e: Exception) {
                logger.error("停止被动扫描服务器失败，端口: $port", e)
                throw NetworkException(ErrorCode.CONNECTION_ERROR, "停止被动扫描服务器失败: ${e.message}", e)
            }
        } catch (e: NetworkException) {
            throw e
        } catch (e: Exception) {
            throw NetworkException(ErrorCode.UNEXPECTED_ERROR, "停止被动扫描时发生意外错误: ${e.message}", e)
        }
    }

    /**
     * 停止所有被动扫描服务器
     *
     * @return 停止的服务器数量
     */
    suspend fun stopAllPassiveScans(): Int = withContext(Dispatchers.IO) {
        val ports = activeServers.keys.toList()
        var stoppedCount = 0

        for (port in ports) {
            try {
                stopPassiveScan(port)
                stoppedCount++
            } catch (e: Exception) {
                logger.error("停止端口 $port 的被动扫描服务器失败", e)
            }
        }

        logger.info("已停止 $stoppedCount 个被动扫描服务器")
        return@withContext stoppedCount
    }

    /**
     * 获取已发现的所有设备
     *
     * @return 设备信息列表
     */
    fun getDiscoveredDevices(): List<DeviceInfo> {
        return discoveredDevices.values.toList()
    }

    /**
     * 清除已发现的设备列表
     */
    fun clearDiscoveredDevices() {
        discoveredDevices.clear()
        logger.info("已清除所有设备信息")
    }

    /**
     * 启动设备清理任务，定期清理过期设备
     */
    private fun startDeviceCleanupTask() {
        // 取消现有任务（如果存在）
        cleanupJob?.cancel()

        cleanupJob = GlobalScope.launch {
            try {
                while (isActive) {
                    try {
                        val expiredCount = cleanupExpiredDevices()
                        if (expiredCount > 0) {
                            logger.info("设备清理任务：已清理 $expiredCount 个过期设备")
                        }
                    } catch (e: Exception) {
                        logger.error("设备清理任务执行失败", e)
                    }

                    // 按配置的间隔等待
                    delay(configOptions.deviceCleanupIntervalMs)
                }
            } catch (e: CancellationException) {
                logger.debug("设备清理任务已取消")
            }
        }

        logger.info("设备清理任务已启动，清理间隔: ${configOptions.deviceCleanupIntervalMs}ms")
    }

    /**
     * 清理过期设备
     *
     * @return 清理的设备数量
     */
    private fun cleanupExpiredDevices(): Int {
        val now = System.currentTimeMillis()
        val expiredDevices = mutableListOf<String>()

        // 查找过期设备
        discoveredDevices.forEach { (ip, device) ->
            // 计算最后活动时间（取发现时间、最后扫描时间、最后消息时间的最大值）
            val lastActivityTime = maxOf(device.discoveryTime, device.lastScanTime, device.lastMessageTime ?: 0)
            // 判断是否过期
            if (now - lastActivityTime > configOptions.deviceExpirationMs) {
                expiredDevices.add(ip)
            }
        }

        // 移除过期设备
        expiredDevices.forEach { ip ->
            discoveredDevices.remove(ip)
        }

        return expiredDevices.size
    }

    /**
     * 启动设备状态监控
     *
     * @param interval 检查间隔(毫秒)
     * @param callback 状态变化回调
     * @return 监控任务ID
     */
    fun startDeviceMonitoring(
        interval: Long = configOptions.deviceMonitoringIntervalMs,
        callback: suspend (DeviceInfo, DeviceStatus) -> Unit
    ): String {
        // 取消现有监控任务
        monitoringJob?.cancel()

        val monitorId = "monitor-${System.currentTimeMillis()}"

        monitoringJob = GlobalScope.launch {
            try {
                logger.info("设备状态监控已启动，监控间隔: ${interval}ms")

                while (isActive) {
                    try {
                        val devices = discoveredDevices.values.toList()
                        logger.debug("开始监控 ${devices.size} 个设备的状态")

                        for (device in devices) {
                            try {
                                // 检查设备是否在线
                                val previousStatus = device.status
                                val isReachable = isPingable(device.ip, configOptions.pingTimeoutMs.toInt())

                                val newStatus = if (isReachable) DeviceStatus.ONLINE else DeviceStatus.OFFLINE

                                // 如果状态发生变化，更新设备状态并调用回调
                                if (newStatus != previousStatus) {
                                    device.status = newStatus
                                    device.lastStatusChangeTime = System.currentTimeMillis()

                                    logger.info("设备 ${device.ip} 状态变化: $previousStatus -> $newStatus")
                                    callback(device, newStatus)
                                }

                                // 更新最后检查时间
                                device.lastScanTime = System.currentTimeMillis()
                            } catch (e: Exception) {
                                logger.error("监控设备 ${device.ip} 状态时发生错误", e)
                            }

                            // 短暂延迟，避免过于频繁的请求
                            delay(100)
                        }
                    } catch (e: Exception) {
                        logger.error("设备状态监控任务执行失败", e)
                    }

                    // 等待下一个监控周期
                    delay(interval)
                }
            } catch (e: CancellationException) {
                logger.info("设备状态监控任务已取消")
            }
        }

        return monitorId
    }

    /**
     * 停止设备状态监控
     */
    fun stopDeviceMonitoring(): Boolean {
        val job = monitoringJob
        if (job != null && job.isActive) {
            job.cancel()
            monitoringJob = null
            logger.info("设备状态监控已停止")
            return true
        }
        return false
    }

    /**
     * 刷新指定设备的状态
     *
     * @param ip 设备IP地址
     * @return 更新后的设备状态，如果设备不存在则返回null
     */
    suspend fun refreshDeviceStatus(ip: String): DeviceStatus? = withContext(Dispatchers.IO) {
        val device = discoveredDevices[ip] ?: return@withContext null

        try {
            // 使用锁确保同一时间只有一个线程在刷新同一设备
            refreshLock.withLock {
                // 检查设备是否可ping通
                val isReachable = isPingable(ip, configOptions.pingTimeoutMs.toInt())

                // 更新设备状态
                val previousStatus = device.status
                val newStatus = if (isReachable) DeviceStatus.ONLINE else DeviceStatus.OFFLINE

                if (newStatus != previousStatus) {
                    device.status = newStatus
                    device.lastStatusChangeTime = System.currentTimeMillis()
                    logger.info("设备 $ip 状态已更新: $previousStatus -> $newStatus")
                }

                // 更新最后检查时间
                device.lastScanTime = System.currentTimeMillis()

                return@withLock newStatus
            }
        } catch (e: Exception) {
            logger.error("刷新设备 $ip 状态时发生错误", e)
            return@withContext device.status
        }
    }

    /**
     * 批量刷新设备状态
     *
     * @param ips 设备IP地址列表，如果为空则刷新所有设备
     * @return 更新后的设备信息映射
     */
    suspend fun refreshDevicesStatus(ips: List<String>? = null): Map<String, DeviceStatus> = coroutineScope {
        val targetDevices = if (ips.isNullOrEmpty()) {
            discoveredDevices.keys.toList()
        } else {
            ips
        }

        val result = ConcurrentHashMap<String, DeviceStatus>()

        // 创建刷新任务
        val jobs = targetDevices.map { ip ->
            async {
                val status = refreshDeviceStatus(ip)
                if (status != null) {
                    result[ip] = status
                }
            }
        }

        // 等待所有任务完成
        jobs.forEach { it.await() }

        return@coroutineScope result
    }

    /**
     * 注册协议探测器
     *
     * @param detector 协议探测器
     */
    fun registerProtocolDetector(detector: ProtocolDetector) {
        protocolDetectors.add(detector)
        logger.debug("已注册协议探测器: ${detector.protocolName}")
    }

    /**
     * 注册默认协议探测器
     */
    private fun registerDefaultProtocolDetectors() {
        // HTTP协议探测器
        registerProtocolDetector(object : ProtocolDetector {
            override val protocolName: String = "HTTP"

            override suspend fun detect(ip: String, port: Int, timeout: Int): Boolean {
                return try {
                    val options = NetClientOptions().setConnectTimeout(timeout)
                    val client = vertx.createNetClient(options)

                    try {
                        val socket = client.connect(port, ip).await()

                        // 发送HTTP GET请求
                        val request = "GET / HTTP/1.0\r\nHost: $ip\r\n\r\n"
                        socket.write(request)

                        // 等待响应
                        val response = CompletableDeferred<String>()

                        socket.handler { buffer ->
                            response.complete(buffer.toString())
                        }

                        socket.exceptionHandler { e ->
                            response.completeExceptionally(e)
                        }

                        // 设置超时
                        withTimeout(timeout.toLong()) {
                            val responseText = response.await()
                            // 判断响应是否符合HTTP协议特征
                            responseText.startsWith("HTTP/")
                        }
                    } finally {
                        client.close()
                    }
                } catch (e: Exception) {
                    false
                }
            }
        })

        // MQTT协议探测器
        registerProtocolDetector(object : ProtocolDetector {
            override val protocolName: String = "MQTT"

            override suspend fun detect(ip: String, port: Int, timeout: Int): Boolean {
                return try {
                    val options = NetClientOptions().setConnectTimeout(timeout)
                    val client = vertx.createNetClient(options)

                    try {
                        val socket = client.connect(port, ip).await()

                        // MQTT CONNECT包的二进制表示
                        val connectPacket = byteArrayOf(
                            0x10, 0x13, // 固定头部
                            0x00, 0x04, 'M'.code.toByte(), 'Q'.code.toByte(), 'T'.code.toByte(), 'T'.code.toByte(), // 协议名
                            0x04, // 协议级别 (MQTT v3.1.1)
                            0x02, // 连接标志
                            0x00, 0x3c, // 保持连接时间 (60秒)
                            0x00, 0x07, 'c'.code.toByte(), 'l'.code.toByte(), 'i'.code.toByte(), 'e'.code.toByte(), 'n'.code.toByte(), 't'.code.toByte(), 'X'.code.toByte() // 客户端ID
                        )

                        socket.write(Buffer.buffer(connectPacket))

                        // 等待响应
                        val response = CompletableDeferred<ByteArray>()

                        socket.handler { buffer ->
                            response.complete(buffer.bytes)
                        }

                        socket.exceptionHandler { e ->
                            response.completeExceptionally(e)
                        }

                        // 设置超时
                        withTimeout(timeout.toLong()) {
                            val responseBytes = response.await()
                            // 检查是否为MQTT CONNACK包（固定头部为0x20）
                            responseBytes.size >= 2 && responseBytes[0].toInt() == 0x20
                        }
                    } finally {
                        client.close()
                    }
                } catch (e: Exception) {
                    false
                }
            }
        })

        // Modbus TCP协议探测器
        registerProtocolDetector(object : ProtocolDetector {
            override val protocolName: String = "Modbus-TCP"

            override suspend fun detect(ip: String, port: Int, timeout: Int): Boolean {
                return try {
                    val options = NetClientOptions().setConnectTimeout(timeout)
                    val client = vertx.createNetClient(options)

                    try {
                        val socket = client.connect(port, ip).await()

                        // Modbus TCP请求 (读取保持寄存器)
                        val modbusRequest = byteArrayOf(
                            0x00, 0x01, // 事务标识符
                            0x00, 0x00, // 协议标识符
                            0x00, 0x06, // 长度
                            0x01, // 单元标识符
                            0x03, // 功能码 (读保持寄存器)
                            0x00, 0x00, // 起始地址
                            0x00, 0x01  // 寄存器数量
                        )

                        socket.write(Buffer.buffer(modbusRequest))

                        // 等待响应
                        val response = CompletableDeferred<ByteArray>()

                        socket.handler { buffer ->
                            response.complete(buffer.bytes)
                        }

                        socket.exceptionHandler { e ->
                            response.completeExceptionally(e)
                        }

                        // 设置超时
                        withTimeout(timeout.toLong()) {
                            val responseBytes = response.await()
                            // 检查是否为有效的Modbus响应（功能码为0x03或异常码0x83）
                            responseBytes.size >= 7 &&
                                    responseBytes[7].toInt() == 0x03 || // 正常响应
                                    responseBytes[7].toInt() == 0x83    // 异常响应
                        }
                    } finally {
                        client.close()
                    }
                } catch (e: Exception) {
                    false
                }
            }
        })

        logger.info("已注册 ${protocolDetectors.size} 个默认协议探测器")
    }

    /**
     * 检测设备使用的协议
     *
     * @param ip 设备IP地址
     * @param port 设备端口
     * @param timeout 超时时间(毫秒)
     * @return 检测到的协议名称，如果无法检测则返回null
     */
    suspend fun detectProtocol(ip: String, port: Int, timeout: Int = configOptions.scanTimeoutMs.toInt()): String? = withContext(Dispatchers.IO) {
        try {
            logger.debug("开始检测设备 $ip:$port 的协议")

            // 验证参数
            if (!isValidIpAddress(ip)) {
                throw NetworkException(ErrorCode.INVALID_PARAMETER, "无效的IP地址格式: $ip")
            }

            if (port < 1 || port > 65535) {
                throw NetworkException(ErrorCode.INVALID_PARAMETER, "端口号必须在1-65535范围内: $port")
            }

            // 首先检查端口是否开放
            if (!isPortOpen(ip, port, timeout)) {
                logger.debug("设备 $ip:$port 端口未开放，无法检测协议")
                return@withContext null
            }

            // 依次尝试各种协议探测器
            for (detector in protocolDetectors) {
                try {
                    logger.debug("尝试检测设备 $ip:$port 是否使用 ${detector.protocolName} 协议")
                    val isDetected = detector.detect(ip, port, timeout)

                    if (isDetected) {
                        logger.info("设备 $ip:$port 检测到协议: ${detector.protocolName}")

                        // 更新设备信息
                        discoveredDevices[ip]?.let { device ->
                            device.protocol = detector.protocolName
                        }

                        return@withContext detector.protocolName
                    }
                } catch (e: Exception) {
                    logger.debug("检测设备 $ip:$port 的 ${detector.protocolName} 协议时发生错误: ${e.message}")
                }

                // 协议检测之间添加短暂延迟，避免请求过于密集
                delay(200)
            }

            logger.debug("设备 $ip:$port 未检测到已知协议")
            return@withContext null
        } catch (e: NetworkException) {
            throw e
        } catch (e: Exception) {
            throw NetworkException(ErrorCode.PROTOCOL_DETECTION_ERROR, "协议检测失败: ${e.message}", e)
        }
    }

    /**
     * 尝试获取指定IP地址对应的MAC地址
     *
     * @param ip 目标IP地址
     * @return MAC地址，如果无法获取则返回null
     */
    private fun getMacAddress(ip: String): String? = runCatching {
        // 检测操作系统类型，执行对应ARP命令
        val osName = System.getProperty("os.name").lowercase()

        val process = when {
            osName.contains("win") -> {
                // Windows系统：arp -a 命令
                Runtime.getRuntime().exec(arrayOf("arp", "-a", ip))
            }
            osName.contains("mac") || osName.contains("darwin") -> {
                // macOS系统：arp -n 命令
                Runtime.getRuntime().exec(arrayOf("/usr/sbin/arp", "-n", ip))
            }
            else -> {
                // Linux或其他Unix系统：arp -n 命令
                Runtime.getRuntime().exec(arrayOf("/usr/sbin/arp", "-n", ip))
            }
        }

        // 等待进程完成并检查退出码
        val exitCode = process.waitFor()
        if (exitCode != 0) {
            logger.warn("获取MAC地址失败，命令执行返回非零退出码: $exitCode")
            return null
        }

        // 读取命令输出
        val inputStream = process.inputStream
        val reader = inputStream.bufferedReader()
        val output = reader.readText()

        // 尝试从ARP输出中提取MAC地址（格式：XX:XX:XX:XX:XX:XX）
        val macPattern = Pattern.compile("([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})")
        val matcher = macPattern.matcher(output)

        if (matcher.find()) {
            val macAddress = matcher.group(0)
            logger.debug("成功获取IP $ip 的MAC地址: $macAddress")
            return macAddress
        } else {
            logger.debug("IP $ip 在ARP缓存中没有对应的MAC地址记录")
            return null
        }
    }.getOrNull().also { result ->
        if (result == null) {
            logger.debug("获取IP $ip 的MAC地址过程中发生异常")
        }
    }

    /**
     * 尝试通过Java API获取本地网络接口的MAC地址
     *
     * @return 本地MAC地址映射，键为IP地址，值为MAC地址
     */
    private fun getLocalMacAddresses(): Map<String, String> {
        val result = mutableMapOf<String, String>()
        try {
            val networkInterfaces = NetworkInterface.getNetworkInterfaces()
            while (networkInterfaces.hasMoreElements()) {
                val networkInterface = networkInterfaces.nextElement()
                // 过滤掉非活动、回环和虚拟接口
                if (networkInterface.isUp && !networkInterface.isLoopback && !networkInterface.isVirtual) {
                    val macBytes = networkInterface.hardwareAddress
                    if (macBytes != null) {
                        // 格式化MAC地址（XX:XX:XX:XX:XX:XX）
                        val macBuilder = StringBuilder()
                        for (i in macBytes.indices) {
                            macBuilder.append(String.format("%02X", macBytes[i]))
                            if (i < macBytes.size - 1) {
                                macBuilder.append(":")
                            }
                        }
                        val macAddress = macBuilder.toString()

                        // 获取该网络接口的所有IP地址
                        val addresses = networkInterface.inetAddresses
                        while (addresses.hasMoreElements()) {
                            val address = addresses.nextElement()
                            // 只处理IPv4地址且非回环地址
                            if (!address.isLoopbackAddress && address.hostAddress.indexOf(':') == -1) {
                                result[address.hostAddress] = macAddress
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            logger.error("获取本地网络接口MAC地址失败", e)
        }
        return result
    }

    /**
     * 更新设备的最后接收消息
     *
     * @param ip 设备IP地址
     * @param message 接收到的消息
     */
    fun updateDeviceLastMessage(ip: String, message: ByteArray) {
        discoveredDevices[ip]?.let { deviceInfo ->
            deviceInfo.lastMessage = message
            deviceInfo.lastMessageTime = System.currentTimeMillis()
        }
    }

    /**
     * 为设备添加标签
     *
     * @param ip 设备IP地址
     * @param tag 标签
     * @return 如果设备存在并成功添加标签返回true，否则返回false
     */
    fun addDeviceTag(ip: String, tag: String): Boolean {
        val device = discoveredDevices[ip] ?: return false
        device.tags.add(tag)
        return true
    }

    /**
     * 移除设备标签
     *
     * @param ip 设备IP地址
     * @param tag 标签
     * @return 如果设备存在并成功移除标签返回true，否则返回false
     */
    fun removeDeviceTag(ip: String, tag: String): Boolean {
        val device = discoveredDevices[ip] ?: return false
        return device.tags.remove(tag)
    }

    /**
     * 获取具有指定标签的所有设备
     *
     * @param tag 标签
     * @return 具有指定标签的设备列表
     */
    fun getDevicesByTag(tag: String): List<DeviceInfo> {
        return discoveredDevices.values.filter { it.tags.contains(tag) }
    }

    /**
     * 释放所有资源
     * 在不再使用NetworkUtils时调用此方法
     */
    suspend fun close() {
        try {
            // 停止所有扫描任务
            scanJobs.keys.forEach { scanId ->
                cancelScan(scanId)
            }

            // 停止设备监控
            stopDeviceMonitoring()

            // 停止设备清理任务
            cleanupJob?.cancel()
            cleanupJob = null

            // 停止所有被动扫描服务器
            stopAllPassiveScans()

            // 关闭调度器
            scheduler.shutdown()
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow()
                }
            } catch (e: InterruptedException) {
                scheduler.shutdownNow()
            }

            logger.info("NetworkUtils资源已释放")
        } catch (e: Exception) {
            logger.error("释放NetworkUtils资源时发生错误", e)
        }
    }
}

/**
 * 设备信息数据类
 *
 * 存储设备的基本信息、网络状态、协议类型等元数据
 *
 * @property ip 设备IP地址（唯一标识）
 * @property macAddress MAC地址
 * @property serialNumber 设备序列号
 * @property deviceKey 设备唯一标识
 * @property openPorts 开放的端口列表
 * @property protocol 设备通信协议
 * @property status 设备状态
 * @property discoveryTime 发现时间(毫秒时间戳)
 * @property lastScanTime 最后扫描时间(毫秒时间戳)
 * @property lastStatusChangeTime 最后状态变更时间(毫秒时间戳)
 * @property connectionType 连接类型(主动/被动)
 * @property deviceType 设备类型
 * @property firmwareVersion 固件版本
 * @property productKey 产品标识
 * @property authType 认证类型
 * @property latitude 纬度
 * @property longitude 经度
 * @property lastMessage 最后接收的消息
 * @property lastMessageTime 最后消息时间
 * @property tags 设备标签
 * @property metadata 设备元数据，可存储额外信息
 */
data class DeviceInfo(
    val ip: String,
    var macAddress: String? = null,
    var serialNumber: String? = null,
    var deviceKey: String? = null,
    val openPorts: List<Int>,
    var protocol: String? = null,
    var status: DeviceStatus = DeviceStatus.UNKNOWN,
    val discoveryTime: Long = System.currentTimeMillis(),
    var lastScanTime: Long = System.currentTimeMillis(),
    var lastStatusChangeTime: Long = System.currentTimeMillis(),
    val connectionType: ConnectionType = ConnectionType.ACTIVE,
    var deviceType: String? = null,
    var firmwareVersion: String? = null,
    var productKey: String? = null,
    var authType: String? = null,
    var latitude: Double? = null,
    var longitude: Double? = null,
    var lastMessage: ByteArray? = null,
    var lastMessageTime: Long? = null,
    val tags: MutableSet<String> = mutableSetOf(),
    val metadata: MutableMap<String, Any> = mutableMapOf()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DeviceInfo

        if (ip != other.ip) return false
        if (macAddress != other.macAddress) return false
        if (serialNumber != other.serialNumber) return false
        if (deviceKey != other.deviceKey) return false
        if (openPorts != other.openPorts) return false
        if (protocol != other.protocol) return false
        if (status != other.status) return false
        if (discoveryTime != other.discoveryTime) return false
        if (lastScanTime != other.lastScanTime) return false
        if (lastStatusChangeTime != other.lastStatusChangeTime) return false
        if (connectionType != other.connectionType) return false
        if (deviceType != other.deviceType) return false
        if (firmwareVersion != other.firmwareVersion) return false
        if (productKey != other.productKey) return false
        if (authType != other.authType) return false
        if (latitude != other.latitude) return false
        if (longitude != other.longitude) return false
        if (lastMessage != null) {
            if (other.lastMessage == null) return false
            if (!lastMessage.contentEquals(other.lastMessage)) return false
        } else if (other.lastMessage != null) return false
        if (lastMessageTime != other.lastMessageTime) return false
        if (tags != other.tags) return false
        if (metadata != other.metadata) return false

        return true
    }

    override fun hashCode(): Int {
        var result = ip.hashCode()
        result = 31 * result + (macAddress?.hashCode() ?: 0)
        result = 31 * result + (serialNumber?.hashCode() ?: 0)
        result = 31 * result + (deviceKey?.hashCode() ?: 0)
        result = 31 * result + openPorts.hashCode()
        result = 31 * result + (protocol?.hashCode() ?: 0)
        result = 31 * result + status.hashCode()
        result = 31 * result + discoveryTime.hashCode()
        result = 31 * result + lastScanTime.hashCode()
        result = 31 * result + lastStatusChangeTime.hashCode()
        result = 31 * result + connectionType.hashCode()
        result = 31 * result + (deviceType?.hashCode() ?: 0)
        result = 31 * result + (firmwareVersion?.hashCode() ?: 0)
        result = 31 * result + (productKey?.hashCode() ?: 0)
        result = 31 * result + (authType?.hashCode() ?: 0)
        result = 31 * result + (latitude?.hashCode() ?: 0)
        result = 31 * result + (longitude?.hashCode() ?: 0)
        result = 31 * result + (lastMessage?.contentHashCode() ?: 0)
        result = 31 * result + (lastMessageTime?.hashCode() ?: 0)
        result = 31 * result + tags.hashCode()
        result = 31 * result + metadata.hashCode()
        return result
    }

    /**
     * 创建设备的副本（用于更新设备信息时保持不可变性）
     */
    fun copy(
        ip: String = this.ip,
        openPorts: List<Int> = this.openPorts,
        status: DeviceStatus = this.status,
        lastScanTime: Long = System.currentTimeMillis()
    ): DeviceInfo {
        val copy = DeviceInfo(
            ip = ip,
            openPorts = openPorts,
            status = status,
            discoveryTime = this.discoveryTime,
            lastScanTime = lastScanTime,
            lastStatusChangeTime = if (status != this.status) System.currentTimeMillis() else this.lastStatusChangeTime,
            connectionType = this.connectionType
        )

        // 复制其他属性
        copy.macAddress = this.macAddress
        copy.serialNumber = this.serialNumber
        copy.deviceKey = this.deviceKey
        copy.protocol = this.protocol
        copy.deviceType = this.deviceType
        copy.firmwareVersion = this.firmwareVersion
        copy.productKey = this.productKey
        copy.authType = this.authType
        copy.latitude = this.latitude
        copy.longitude = this.longitude
        copy.lastMessage = this.lastMessage
        copy.lastMessageTime = this.lastMessageTime

        copy.tags.addAll(this.tags)
        copy.metadata.putAll(this.metadata)

        return copy
    }
}


/**
 * 网络工具配置类
 *
 * 存储扫描参数、设备管理策略、监控配置等可配置项
 */
data class NetworkUtilsConfig(
    // 扫描配置
    val scanTimeoutMs: Long = 5000,              // 扫描超时时间（毫秒）
    val scanThreads: Int = 10,                   // 扫描线程数
    val scanRateLimit: Int = 100,                // 每秒最大扫描IP数
    val portScanDelayMs: Long = 50,              // 端口扫描间隔（毫秒）

    // 设备管理配置
    val deviceCacheTtlMs: Long = 3600000,        // 设备缓存过期时间（1小时）
    val deviceExpirationMs: Long = 86400000,     // 设备记录过期时间（24小时）
    val deviceCleanupIntervalMs: Long = 3600000, // 设备清理任务间隔（1小时）
    val enableDeviceCleanup: Boolean = true,     // 是否启用设备清理

    // 监控配置
    val deviceMonitoringIntervalMs: Long = 60000, // 设备监控间隔（1分钟）
    val pingTimeoutMs: Long = 2000,              // Ping超时时间（毫秒）

    // 协议检测配置
    val autoDetectProtocol: Boolean = true        // 是否自动检测协议
)

/**
 * 扫描状态类
 *
 * 用于反馈扫描任务的进度和统计信息
 */
data class ScanStatus(
    val scanId: String,                  // 扫描任务ID
    val progress: Int,                   // 扫描进度（百分比）
    val statistics: ScanStatistics,      // 扫描统计信息
    val isCompleted: Boolean,            // 是否完成
    val elapsedTime: Long = 0,           // 已用时间（毫秒）
    val estimatedRemainingTime: Long = 0,// 预计剩余时间（毫秒）
    val completionTime: Long = 0,        // 完成时间（时间戳）
    val duration: Long = 0               // 总耗时（毫秒）
)

/**
 * 扫描统计信息类
 *
 * 记录扫描过程中的成功、失败、跳过、错误数量
 */
class ScanStatistics {
    var successCount: Int = 0    // 成功发现设备数
        private set
    var failedCount: Int = 0     // 扫描失败数（设备不可达）
        private set
    var skippedCount: Int = 0    // 跳过的设备数（缓存命中）
        private set
    var errorCount: Int = 0      // 扫描错误数（异常）
        private set
    var lastLogTime: Long = System.currentTimeMillis()  // 最后日志时间

    fun incrementSuccess() {
        successCount++
    }

    fun incrementFailed() {
        failedCount++
    }

    fun incrementSkipped() {
        skippedCount++
    }

    fun incrementError() {
        errorCount++
    }

    /** 总处理设备数 */
    val totalProcessed: Int
        get() = successCount + failedCount + skippedCount + errorCount
}

/**
 * 协议探测器接口
 *
 * 定义协议检测的标准接口，用于实现不同协议的检测逻辑
 */
interface ProtocolDetector {
    /**
     * 协议名称
     */
    val protocolName: String

    /**
     * 检测指定IP和端口是否使用此协议
     *
     * @param ip 设备IP地址
     * @param port 设备端口
     * @param timeout 超时时间(毫秒)
     * @return 如果检测到协议返回true，否则返回false
     */
    suspend fun detect(ip: String, port: Int, timeout: Int): Boolean
}

/**
 * 速率限制器
 *
 * 用于控制扫描速率，避免网络拥塞或触发防护机制
 */
class RateLimiter(private val permitsPerSecond: Int) {
    private var lastPermitTime = System.nanoTime()
    private val intervalNanos = 1_000_000_000.0 / permitsPerSecond  // 每个许可的时间间隔（纳秒）
    private val mutex = Mutex()  // 确保线程安全

    /**
     * 获取一个许可，如果需要则等待
     */
    suspend fun acquire() {
        mutex.withLock {
            val now = System.nanoTime()
            val elapsed = now - lastPermitTime
            val waitTime = intervalNanos - elapsed / 1_000_000.0  // 转换为毫秒

            if (waitTime > 0) {
                delay(waitTime.toLong())
            }

            lastPermitTime = System.nanoTime()
        }
    }
}

/**
 * 网络异常类
 *
 * 封装网络操作中的异常信息，包含错误码和描述
 */
class NetworkException(
    val errorCode: ErrorCode,
    message: String,
    cause: Throwable? = null
) : Exception("${errorCode.code}: ${errorCode.message} - $message", cause)

/**
 * 错误码密封类
 *
 * 定义系统中可能的错误类型及编码
 */
sealed class ErrorCode(val code: String, val message: String) {
    object INVALID_PARAMETER : ErrorCode("E001", "无效参数")
    object SCAN_ERROR : ErrorCode("E002", "扫描错误")
    object CONNECTION_ERROR : ErrorCode("E003", "连接错误")
    object PROTOCOL_DETECTION_ERROR : ErrorCode("E004", "协议检测错误")
    object SERVER_ALREADY_RUNNING : ErrorCode("E005", "服务器已运行")
    object SERVER_NOT_FOUND : ErrorCode("E006", "服务器未找到")
    object UNEXPECTED_ERROR : ErrorCode("E999", "意外错误")
}

/**
 * 设备状态密封类
 *
 * 定义设备可能的状态
 */
sealed class DeviceStatus(val code: String, val description: String) {
    object ONLINE : DeviceStatus("online", "在线")
    object OFFLINE : DeviceStatus("offline", "离线")
    object UNKNOWN : DeviceStatus("unknown", "未知状态")
    object DISABLED : DeviceStatus("disabled", "禁用")
    object ERROR : DeviceStatus("error", "错误状态")
}

/**
 * 连接类型密封类
 *
 * 定义设备的发现方式（主动扫描/被动连接）
 */
sealed class ConnectionType(val code: String, val description: String) {
    object ACTIVE : ConnectionType("active", "主动扫描发现")
    object PASSIVE : ConnectionType("passive", "被动等待连接")
}
