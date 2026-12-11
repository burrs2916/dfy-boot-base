package cn.iocoder.dfy.module.iot.spray.utils

import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetClient
import io.vertx.core.net.NetClientOptions
import io.vertx.kotlin.coroutines.await
import io.vertx.kotlin.coroutines.coAwait
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.withPermit
import org.apache.commons.net.util.SubnetUtils
import org.slf4j.LoggerFactory
import java.net.InetAddress
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * 网络工具类
 *
 * 提供网络扫描、设备发现和连接测试等功能
 *
 * @author lwc
 * @date 2023-07-05
 */
class NetworkUtils(private val vertx: Vertx, private val defaultScanTimeoutMs: Long = 5000) {

    private val logger = LoggerFactory.getLogger(NetworkUtils::class.java)

    // 存储已发现设备的信息
    private val discoveredDevices = ConcurrentHashMap<String, DeviceInfo>()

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
            subnetUtils.isInclusiveHostCount = false // 不包含网络地址和广播地址，只包含有效主机地址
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
     */
    suspend fun isPortOpen(ip: String, port: Int, timeout: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val options = NetClientOptions()
                .setConnectTimeout(timeout)
                .setReconnectAttempts(0)

            val client = vertx.createNetClient(options)
            try {
                client.connect(port, ip).coAwait()
                logger.debug("端口开放: $ip:$port")
                return@withContext true
            } catch (e: Exception) {
                logger.debug("端口关闭或无法连接: $ip:$port")
                return@withContext false
            } finally {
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
     */
    suspend fun isPingable(ip: String, timeout: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            // 检查是否为特殊地址（网段地址或广播地址）
            if (isSpecialAddress(ip)) {
                logger.debug("跳过特殊地址 $ip 的ping操作")
                return@withContext false
            }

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
     * 主动扫描网段内的设备
     *
     * @param cidr CIDR格式的网段表示，如"192.168.1.0/24"
     * @param ports 要扫描的端口列表
     * @param timeout 连接超时时间(毫秒)
     * @param threads 扫描线程数
     * @param callback 发现设备时的回调函数
     */
    suspend fun scanNetwork(
        cidr: String,
        ports: List<Int>,
        timeout: Int = defaultScanTimeoutMs.toInt(),
        threads: Int = 10,
        callback: suspend (DeviceInfo) -> Unit
    ) = coroutineScope {
        val ipAddresses = parseCIDR(cidr)
        val counter = AtomicInteger(0)
        val total = ipAddresses.size

        logger.info("开始扫描网段 $cidr (${ipAddresses.size} 个IP地址)")

        // 创建扫描任务队列
        val jobs = mutableListOf<Job>()

        // 使用信号量限制并发数
        val semaphore = kotlinx.coroutines.sync.Semaphore(threads)

        for (ip in ipAddresses) {
            val job = launch {
                semaphore.withPermit {
                    try {
                        // 首先检查是否可ping通
                        val pingable = isPingable(ip, timeout)

                        if (pingable) {
                            // 检查指定端口
                            val openPorts = mutableListOf<Int>()

                            for (port in ports) {
                                if (isPortOpen(ip, port, timeout)) {
                                    openPorts.add(port)
                                }
                            }

                            if (openPorts.isNotEmpty()) {
                                val deviceInfo = DeviceInfo(
                                    ip = ip,
                                    openPorts = openPorts,
                                    status = DeviceStatus.ONLINE,
                                    discoveryTime = System.currentTimeMillis()
                                )

                                discoveredDevices[ip] = deviceInfo
                                callback(deviceInfo)

                                logger.info("发现设备: $ip, 开放端口: $openPorts")
                            }
                        }
                    } catch (e: Exception) {
                        logger.error("扫描IP $ip 时发生错误", e)
                    } finally {
                        val processed = counter.incrementAndGet()
                        if (processed % 10 == 0 || processed == total) {
                            logger.info("扫描进度: $processed/$total (${(processed * 100 / total)}%)")
                        }
                    }
                }
            }
            jobs.add(job)
        }

        // 等待所有扫描任务完成
        jobs.forEach { it.join() }

        logger.info("网段扫描完成，共发现 ${discoveredDevices.size} 个设备")
    }

    /**
     * 连接到指定设备并发送测试消息
     *
     * @param ip 设备IP地址
     * @param port 设备端口
     * @param message 要发送的测试消息
     * @param timeout 连接超时时间(毫秒)
     * @return 设备响应的消息
     * @throws Exception 如果连接或通信失败
     */
    suspend fun testDeviceConnection(
        ip: String,
        port: Int,
        message: ByteArray,
        timeout: Int = defaultScanTimeoutMs.toInt()
    ): ByteArray = withContext(Dispatchers.IO) {
        val options = NetClientOptions()
            .setConnectTimeout(timeout)
            .setReconnectAttempts(0)

        val client = vertx.createNetClient(options)
        try {
            val socket = client.connect(port, ip).coAwait()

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
     */
    suspend fun startPassiveScan(
        port: Int,
        host: String = "0.0.0.0",
        callback: suspend (DeviceInfo, io.vertx.core.net.NetSocket) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val serverId = "passive-scan-$port"

        try {
            val server = vertx.createNetServer()

            server.connectHandler { socket ->
                val remoteAddress = socket.remoteAddress()
                val ip = remoteAddress.host()
                val clientPort = remoteAddress.port()

                logger.info("新客户端连接: $ip:$clientPort")

                val deviceInfo = DeviceInfo(
                    ip = ip,
                    openPorts = listOf(clientPort),
                    status = DeviceStatus.ONLINE,
                    discoveryTime = System.currentTimeMillis(),
                    connectionType = ConnectionType.PASSIVE
                )

                discoveredDevices[ip] = deviceInfo

                // 在协程中调用回调
                GlobalScope.launch {
                    try {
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
                }
            }

            server.listen(port, host).coAwait()
            logger.info("被动扫描服务器启动成功，监听 $host:$port")

            return@withContext serverId
        } catch (e: Exception) {
            logger.error("启动被动扫描服务器失败", e)
            throw e
        }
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
    }
}

/**
 * 设备信息数据类
 *
 * @property ip 设备IP地址
 * @property openPorts 开放的端口列表
 * @property status 设备状态
 * @property discoveryTime 发现时间(毫秒时间戳)
 * @property connectionType 连接类型(主动/被动)
 * @property metadata 设备元数据，可存储额外信息
 */
data class DeviceInfo(
    val ip: String,
    val openPorts: List<Int>,
    var status: DeviceStatus = DeviceStatus.UNKNOWN,
    val discoveryTime: Long = System.currentTimeMillis(),
    val connectionType: ConnectionType = ConnectionType.ACTIVE,
    val metadata: MutableMap<String, Any> = mutableMapOf()
)

/**
 * 设备状态枚举
 */
enum class DeviceStatus {
    ONLINE,    // 在线
    OFFLINE,   // 离线
    UNKNOWN    // 未知状态
}

/**
 * 连接类型枚举
 */
enum class ConnectionType {
    ACTIVE,    // 主动扫描发现
    PASSIVE    // 被动等待连接
}