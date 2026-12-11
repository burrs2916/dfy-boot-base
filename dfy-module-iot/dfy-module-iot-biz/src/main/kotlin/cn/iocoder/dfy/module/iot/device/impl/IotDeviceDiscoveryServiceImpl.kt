package cn.iocoder.dfy.module.iot.spray.service.impl

import cn.iocoder.dfy.framework.common.exception.ServiceException
import cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception
import cn.iocoder.dfy.module.iot.api.device.vo.IotDiscoveredDeviceVO
import cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants
import cn.iocoder.dfy.module.iot.service.device.IotDeviceDiscoveryService
import cn.iocoder.dfy.module.iot.spray.utils.ConnectionType
import cn.iocoder.dfy.module.iot.spray.utils.DeviceInfo
import cn.iocoder.dfy.module.iot.spray.utils.DeviceStatus
import cn.iocoder.dfy.module.iot.spray.utils.IotBitOperator
import cn.iocoder.dfy.module.iot.spray.utils.IotNetworkUtils
import io.vertx.core.Vertx
import io.vertx.core.net.NetSocket
import kotlinx.atomicfu.AtomicInt
import kotlinx.atomicfu.atomic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.ClosedSendChannelException
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class IotDeviceDiscoveryServiceImpl(
    private val vertx: Vertx
) : IotDeviceDiscoveryService {

    private val logger = LoggerFactory.getLogger(javaClass)

    /**
     * IoT网络工具实例
     * 用于设备扫描、网络探测等底层网络操作
     */
    private val networkUtils = IotNetworkUtils(vertx)

    /**
     * IO操作专用协程作用域
     * 用于执行网络请求、文件IO等阻塞性操作
     */
    private val ioScope = CoroutineScope(Dispatchers.IO)

    // 定义通道状态常量
    private companion object {
        const val CHANNEL_OPEN = 0    // 通道打开状态
        const val CHANNEL_CLOSED = 1  // 通道关闭状态
    }

    override suspend fun passiveScanDevices(
        portRange: String,
        protocol: String,
        timeout: Int?
    ): Flow<IotDiscoveredDeviceVO> = callbackFlow {
        val pendingCount = atomic(0)// 原子计数器：记录已发起但尚未完成的数据发送任务数量,用于跟踪并发场景中待处理的任务，确保数据传输的完整性
        val completedCount = atomic(0)//原子计数器：记录已成功完成的数据发送任务数量,与 pendingCount 配合使用，可判断所有任务是否已处理完毕（pendingCount == completedCount）
        val channelStatus = atomic(CHANNEL_OPEN) // 使用AtomicInt作为通道关闭状态标记（0:打开, 1:关闭,此处标记通道打开

        try {
            logger.info("开始被动扫描，端口: $portRange, 协议: $protocol")
            networkUtils.clearDiscoveredDevices()//首先，清除已接发现设备列表
            val ports = networkUtils.validatePorts(portRange)//校验端口的合法性，前端已经校验，此处校验，避免遗漏
            if (ports.isEmpty()) {
                throw exception(ErrorCodeConstants.DEVICE_PORT_RANGE_INVALID,":${ports}")
            }
            var port = ports.first()


            var timeoutJob: Job? = null// 声明超时任务变量，用于后续可能的取消操作（初始化为null表示未启用超时）
            if (timeout != null && timeout > 0) {// 判断是否需要启用超时机制（当超时时间不为null且大于0时生效）
                timeoutJob = ioScope.launch { // 在IO协程作用域中启动超时监测协程，并将任务引用保存到timeoutJob
                    delay(timeout.toLong())// 挂起指定的超时时间（单位：毫秒）
                    logger.info("被动扫描超时（${timeout}ms），关闭数据通道")// 超时时间到达，打印日志记录超时事件
                    if (channelStatus.compareAndSet(CHANNEL_OPEN, CHANNEL_CLOSED)) {// 原子操作检查并更新通道状态：仅当通道仍为打开状态时，才改为关闭状态
                        close() // 状态更新成功后，关闭数据通道（终止数据发送）
                    }
                }
            }

            try {
                runBlocking {
                    networkUtils.startPassiveScan(port, "0.0.0.0") { deviceInfo, socket ->
                        // 检查通道是否已关闭，避免创建新的处理任务
                        if (channelStatus.value == CHANNEL_OPEN) {
                            ioScope.launch {
                                handleClientConnection(
                                    deviceInfo,
                                    socket,
                                    channel,
                                    protocol,
                                    pendingCount,
                                    completedCount,
                                    channelStatus
                                )
                            }
                        } else {
                            socket.close()
                        }
                    }
                }

                logger.info("被动扫描服务器已启动，端口: $port")

                // 发送前检查通道状态
                if (channelStatus.value == CHANNEL_OPEN) {
                    pendingCount.incrementAndGet()
                    val serverInfo = IotDiscoveredDeviceVO().apply {
                        ip = "0.0.0.0"
                        port = port
                        this.protocol = protocol
                        status = "server_started"
                        message = "服务器已启动，等待设备连接"
                    }
                    safeSend(channel, serverInfo) {
                        pendingCount.decrementAndGet()
                    }
                    completedCount.incrementAndGet()
                }

            } catch (e: Exception) {
                logger.error("启动被动扫描失败", e)
                throw ServiceException(500, "启动扫描失败: ${e.message}")
            }

            awaitClose {
                if (channelStatus.compareAndSet(CHANNEL_OPEN, CHANNEL_CLOSED)) {
                    timeoutJob?.cancel()
                    if (pendingCount.value != completedCount.value) {
                        logger.error("通道提前关闭！未完成传输: ${pendingCount.value - completedCount.value} 条数据")
                    }
                    try {
                        runBlocking { networkUtils.stopAllPassiveScans() }
                        networkUtils.clearDiscoveredDevices()
                        logger.info("被动扫描资源已清理")
                    } catch (e: Exception) {
                        logger.error("停止被动扫描服务器时发生错误", e)
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.error("被动扫描设备失败", e)
            throw ServiceException(500, "扫描设备失败: ${e.message}")
        }
    }

    /**
     * 处理客户端连接的核心函数
     *
     * @param deviceInfo 设备信息对象
     *                   包含设备IP、MAC地址、开放端口等基础信息，用于标识和描述连接的设备
     * @param socket 网络套接字实例
     *               代表与客户端的TCP连接，用于实际的数据读写操作，是设备通信的物理通道
     * @param channel 数据发送通道
     *                用于将设备信息（IotDiscoveredDeviceVO）发送到其他组件（如设备管理模块）
     *                采用协程通道实现异步数据传递，解耦连接处理与后续业务逻辑
     * @param protocol 协议类型字符串
     *                 标识设备使用的通信协议（如"MQTT"、"HTTP"），用于适配不同的协议处理逻辑
     * @param pendingCount 待处理任务计数器
     *                     原子整数类型，用于跟踪当前未完成的连接处理任务数量，支持并发安全操作
     * @param completedCount 已完成任务计数器
     *                       原子整数类型，记录已成功处理的连接数量，用于统计和监控
     * @param channelStatus 通道状态标记
     *                      原子整数类型，通过数值标识通道的生命周期状态（如0=关闭，1=打开）
     *                      用于多线程环境下安全地检查和更新通道状态，避免并发状态不一致
     */
    private suspend fun handleClientConnection(
        deviceInfo: DeviceInfo,
        socket: NetSocket,
        channel: SendChannel<IotDiscoveredDeviceVO>,
        protocol: String,
        pendingCount: AtomicInt,
        completedCount: AtomicInt,
        channelStatus: AtomicInt // 使用AtomicInt作为状态标记
    ) {

        println(deviceInfo)
        // 如果通道已关闭，直接返回
        if (channelStatus.value == CHANNEL_CLOSED) {
            logger.warn("通道已关闭，不再处理新连接: ${deviceInfo.ip}")
            socket.close()
            return
        }

        try {
            logger.info("处理新客户端连接: ${deviceInfo.ip}")

            // 原子性地增加待处理任务计数器的值
            // 每当有新的设备相关任务（如连接处理、状态更新等）开始时调用
            // 使用AtomicInt的incrementAndGet()保证多线程/多协程并发环境下计数准确
            // 与后续的decrementAndGet()操作配合，形成任务生命周期的完整跟踪
            // 用于监控系统当前待处理的任务总量，为流量控制和负载均衡提供数据支持
            pendingCount.incrementAndGet()
            val deviceVO = convertToDeviceVO(deviceInfo, protocol)
            // 通过安全发送方法向通道传递设备信息值对象
            // safeSend：封装了通道发送逻辑的工具方法，内部处理通道关闭、缓冲区满等异常情况
            // 确保消息发送过程不会因通道状态异常而崩溃，提高系统稳定性
            // channel：用于传递设备信息的协程通道（SendChannel），实现生产者-消费者模式的解耦
            // deviceVO：设备信息的值对象（Value Object），包含需要传递的设备详情（如IP、状态、协议等）
            safeSend(channel, deviceVO) {
                // 发送完成后的回调函数：原子性减少待处理任务计数器
                // 无论消息发送成功或失败，都会执行此回调，保证待处理任务数准确递减
                // 与之前的pendingCount.incrementAndGet()形成配对操作，确保任务计数平衡
                // 避免因异常导致的计数偏差，为并发场景下的任务监控提供可靠数据
                pendingCount.decrementAndGet()
            }
            // 原子性地增加已完成任务计数器的值
            // 当一个设备相关任务（如连接处理、信息同步、状态更新等）完整执行完毕后调用
            // 使用AtomicInt的incrementAndGet()方法，保证在多线程/多协程并发场景下计数准确无误
            // 该计数器与pendingCount配合使用，可实时反映任务处理进度（已完成数/总任务数）
            // 同时为系统监控提供关键指标，用于评估处理效率、排查积压问题
            completedCount.incrementAndGet()

            // 注册数据接收处理器
            socket.handler { buffer ->
                ioScope.launch {
                    // 检查通道状态
                    if (channelStatus.value == CHANNEL_CLOSED) {
                        logger.warn("通道已关闭，忽略来自 ${deviceInfo.ip} 的数据")
                        return@launch
                    }

                    try {
                        val data = buffer.bytes
                        logger.info("收到客户端 ${deviceInfo.ip} 数据，长度: ${data.size} 字节")

                        deviceInfo.lastMessage = data
                        deviceInfo.lastMessageTime = System.currentTimeMillis()

                        val parsedData = IotBitOperator.parseData(data)
                        updateDeviceInfo(deviceInfo, parsedData)

                        val updatedVO = convertToDeviceVO(deviceInfo, protocol).apply {
                            if (parsedData.containsKey("error")) {
                                message = parsedData["error"] as String
                            } else {
                                @Suppress("UNCHECKED_CAST")
                                metadata = parsedData as Map<String, Any>
                                if (parsedData.containsKey("deviceId")) {
                                    deviceId = parsedData["deviceId"] as String
                                }
                                if (parsedData.containsKey("firmwareVersion")) {
                                    firmwareVersion = parsedData["firmwareVersion"] as String
                                }
                            }
                        }

                        pendingCount.incrementAndGet()
                        // 使用安全发送方法
                        safeSend(channel, updatedVO) {
                            pendingCount.decrementAndGet()
                        }
                        completedCount.incrementAndGet()

                        printDeviceVO(updatedVO)
                        logger.debug("成功发送设备数据: ${deviceInfo.ip}")

                        // 检查是否完成所有数据传输
                        if (pendingCount.value == completedCount.value) {
                            logger.info("所有数据传输完成，关闭通道")
                            if (channelStatus.compareAndSet(CHANNEL_OPEN, CHANNEL_CLOSED)) {
                                channel.close()
                            }
                        }
                    } catch (e: Exception) {
                        logger.error("处理客户端数据时发生错误", e)
                        pendingCount.decrementAndGet()
                    }
                }
            }

            // 注册连接断开处理器
            socket.closeHandler {
                ioScope.launch {
                    // 检查通道状态
                    if (channelStatus.value == CHANNEL_CLOSED) {
                        logger.warn("通道已关闭，忽略 ${deviceInfo.ip} 的断开事件")
                        return@launch
                    }

                    try {
                        logger.info("客户端断开连接: ${deviceInfo.ip}")
                        deviceInfo.status = DeviceStatus.OFFLINE

                        // 原子性增加待处理任务计数器的值
                        // 每有一个新设备连接请求进入时，通过此操作标记任务开始
                        // incrementAndGet() 保证在多线程/多协程并发场景下计数准确（先+1再返回新值）
                        // 用于跟踪当前正在处理但尚未完成的设备连接任务总量，支持后续流量控制和进度监控
                        pendingCount.incrementAndGet()
                        val offlineVO = convertToDeviceVO(deviceInfo, protocol).apply {
                            status = "offline"
                            message = "设备已断开连接"
                        }
                        // 通过安全发送方法向通道传递设备离线信息
                        // safeSend 是封装了异常处理的通道发送工具方法，确保在通道关闭/阻塞等异常状态下不会崩溃
                        // 适用于需要可靠传递消息的场景（此处为设备离线事件的通知）
                        safeSend(channel, offlineVO) {
                            // 发送完成后的回调逻辑：原子性减少待处理任务计数器
                            // 无论消息发送成功/失败，都确保待处理计数正确递减，与之前的 increment 操作形成闭环
                            // 保证多协程并发场景下任务统计的准确性，避免计数泄露
                            pendingCount.decrementAndGet()
                        }
                        // 原子性增加已完成任务计数器的值
                        // 当一个设备连接的完整处理流程（如信息获取、事件发送、协议握手等）完成后调用
                        // incrementAndGet() 确保在多线程/多协程环境下计数准确（先+1再返回新值）
                        // 用于统计已成功处理的设备连接数量，可结合 pendingCount 计算处理进度（completedCount / 总任务数）
                        // 同时为系统监控提供关键指标，反映连接处理的效率和成功率
                        completedCount.incrementAndGet()
                        logger.debug("成功发送设备离线状态: ${deviceInfo.ip}")

                        // 检查是否完成所有数据传输
                        if (pendingCount.value == completedCount.value) {
                            logger.info("所有数据传输完成，关闭通道")
                            if (channelStatus.compareAndSet(CHANNEL_OPEN, CHANNEL_CLOSED)) {
                                channel.close()
                            }
                        }
                    } catch (e: Exception) {
                        logger.error("处理客户端断开连接时发生错误", e)
                        pendingCount.decrementAndGet()
                    }
                }
            }

        } catch (e: Exception) {
            logger.error("处理客户端连接时发生错误", e)
        }
    }

    /**
     * 安全发送数据到通道
     * @param channel 发送通道
     * @param data 要发送的数据
     * @param onFailure 发送失败时的回调
     */
    private suspend fun <T> safeSend(channel: SendChannel<T>, data: T, onFailure: () -> Unit) {
        try {
            // 先检查通道是否已关闭
            if (!channel.isClosedForSend) {
                channel.send(data)
            } else {
                logger.warn("通道已关闭，无法发送数据")
                onFailure()
            }
        } catch (e: ClosedSendChannelException) {
            logger.warn("发送数据时通道已关闭", e)
            onFailure()
        } catch (e: Exception) {
            logger.error("发送数据失败", e)
            onFailure()
        }
    }

    private fun printDeviceVO(vo: IotDiscoveredDeviceVO) {
        logger.info("===== 设备信息开始 =====")
        logger.info("IP地址: ${vo.ip ?: "未知"}")
        logger.info("端口: ${vo.port ?: "未知"}")
        logger.info("协议: ${vo.protocol ?: "未知"}")
        logger.info("状态: ${vo.status ?: "未知"}")
        logger.info("MAC地址: ${vo.macAddress ?: "未获取"}")
        logger.info("设备ID: ${vo.deviceId ?: "未获取"}")
        logger.info("设备类型: ${vo.deviceType ?: "未知"}")
        logger.info("固件版本: ${vo.firmwareVersion ?: "未知"}")
        logger.info("连接类型: ${vo.connectionType ?: "未知"}")
        logger.info("元数据: ${vo.metadata ?: "无"}")
        logger.info("===== 设备信息结束 =====")
    }

    /**
     * 根据解析后的设备数据更新DeviceInfo对象的属性
     * 采用"补全式更新"策略：仅在目标属性为空时，用解析数据填充，避免覆盖已有有效值
     *
     * @param deviceInfo 待更新的设备信息对象（基础信息已初始化，部分详情可能为空）
     * @param parsedData 解析后的设备数据映射（来自IotBitOperator.parseData()的返回结果）
     */
    private fun updateDeviceInfo(deviceInfo: DeviceInfo, parsedData: Map<String, Any>) {
        // 更新MAC地址：仅当解析数据包含MAC且当前设备MAC为空时填充
        if (parsedData.containsKey("mac") && deviceInfo.macAddress == null) {
            deviceInfo.macAddress = parsedData["mac"] as String
        }

        // 更新设备唯一标识：仅当解析数据包含deviceId且当前设备Key为空时填充
        if (parsedData.containsKey("deviceId") && deviceInfo.deviceKey == null) {
            deviceInfo.deviceKey = parsedData["deviceId"] as String
        }

        // 更新设备类型：仅当解析数据包含deviceType且当前设备类型为空时填充
        // 将解析的类型编码转换为可读性强的类型名称
        if (parsedData.containsKey("deviceType") && deviceInfo.deviceType == null) {
            val deviceTypeCode = parsedData["deviceType"] as Int
            deviceInfo.deviceType = when (deviceTypeCode) {
                1 -> "喷雾设备"       // 类型编码1对应喷雾设备
                2 -> "传感器设备"     // 类型编码2对应传感器设备
                else -> "未知设备($deviceTypeCode)" // 未定义编码用"未知"标记并保留原始编码
            }
        }

        // 更新固件版本：仅当解析数据包含固件版本且当前版本为空时填充
        if (parsedData.containsKey("firmwareVersion") && deviceInfo.firmwareVersion == null) {
            deviceInfo.firmwareVersion = parsedData["firmwareVersion"] as String
        }

        // 更新设备状态：只要解析数据包含状态码，就更新（状态可能动态变化，允许覆盖）
        // 将解析的状态编码转换为DeviceStatus枚举值
        if (parsedData.containsKey("status")) {
            val statusCode = parsedData["status"] as Int
            deviceInfo.status = when (statusCode) {
                0 -> DeviceStatus.UNKNOWN  // 状态码0对应未知状态
                1 -> DeviceStatus.OFFLINE // 状态码1对应离线
                2 -> DeviceStatus.ONLINE  // 状态码2对应在线
                3 -> DeviceStatus.DISABLED // 状态码3对应禁用
                else -> DeviceStatus.UNKNOWN // 未定义编码默认未知状态
            }
        }
    }
    private fun convertToDeviceVO(
        deviceInfo: DeviceInfo,
        protocolType: String? = null
    ): IotDiscoveredDeviceVO {
        return IotDiscoveredDeviceVO().apply {
            ip = deviceInfo.ip
            port = deviceInfo.openPorts.firstOrNull()
            protocol = protocolType ?: deviceInfo.protocol
            macAddress = deviceInfo.macAddress
            deviceType = deviceInfo.deviceType
            status = when (deviceInfo.status) {
                DeviceStatus.ONLINE -> "online"
                DeviceStatus.OFFLINE -> "offline"
                DeviceStatus.UNKNOWN -> "unknown"
                DeviceStatus.DISABLED -> "disabled"
                DeviceStatus.ERROR -> "error"
                else -> "unknown"
            }
            serialNumber = deviceInfo.serialNumber
            firmwareVersion = deviceInfo.firmwareVersion
            deviceId = deviceInfo.deviceKey
            discoveryTime = deviceInfo.discoveryTime
            lastMessageTime = deviceInfo.lastMessageTime
            connectionType = when (deviceInfo.connectionType) {
                ConnectionType.ACTIVE -> "active"
                ConnectionType.PASSIVE -> "passive"
                else -> "unknown"
            }
            productKey = deviceInfo.productKey
            tags = deviceInfo.tags.toList()
            openPorts = deviceInfo.openPorts
        }
    }
}
