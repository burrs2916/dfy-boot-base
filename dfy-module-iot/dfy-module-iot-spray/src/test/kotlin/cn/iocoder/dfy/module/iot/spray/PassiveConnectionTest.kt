package cn.iocoder.dfy.module.iot.spray

import cn.iocoder.dfy.module.iot.spray.protocol.generic.LoggingDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolEncoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolMsg
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayConstants
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayProtocolHandler
import cn.iocoder.dfy.module.iot.spray.server.TcpServer
import cn.iocoder.dfy.module.iot.spray.utils.HexUtils
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetSocket
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.slf4j.LoggerFactory
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference


/**
 * 被动连接测试类
 *
 * 用于测试客户端主动连接到服务器的场景，包括数据解析和命令发送
 *
 * @author lwc
 * @date 2023-07-06
 */
class PassiveConnectionTest {

    private val logger = LoggerFactory.getLogger(PassiveConnectionTest::class.java)
    private lateinit var vertx: Vertx
    private lateinit var protocolDecoder: ProtocolDecoder
    private lateinit var protocolEncoder: ProtocolEncoder
    private lateinit var loggingDecoder: LoggingDecoder
    private lateinit var sprayProtocolHandler: SprayProtocolHandler
    private lateinit var hexUtils: HexUtils
    private lateinit var tcpServer: TcpServer

    // 测试端口
    private val testPort = 36750
    private val testHost = "0.0.0.0"

    // 存储连接的客户端
    private val connectedClients = mutableMapOf<String, NetSocket>()

    // 存储解析出的客户端信息
    private val clientInfoMap = mutableMapOf<String, ClientInfo>()

    @Before
    fun setUp() {
        vertx = Vertx.vertx()
        protocolDecoder = ProtocolDecoder()
        protocolEncoder = ProtocolEncoder()
        loggingDecoder = LoggingDecoder()
        sprayProtocolHandler = SprayProtocolHandler()
        hexUtils = HexUtils()

        // 创建TCP服务器
        tcpServer = TcpServer(
            vertx = vertx,
            host = testHost,
            port = testPort,
            protocolDecoder = protocolDecoder,
            loggingDecoder = loggingDecoder,
            enableLogging = true
        )

        // 设置消息处理器
        tcpServer.setMessageHandler { msg, socket ->
            processClientMessage(msg, socket)
        }

        // 注意：TcpServer类没有setConnectHandler方法，客户端连接由TcpServer内部处理
        // 我们可以通过定期检查TcpServer的客户端列表来获取连接信息

        // 设置定时器，定期检查新连接的客户端
        vertx.setPeriodic(1000) { _ ->
            val currentClientIds = tcpServer.getClientIds()

            // 检查新连接的客户端
            currentClientIds.forEach { clientId ->
                if (!connectedClients.containsKey(clientId)) {
                    // 获取客户端Socket
                    val socket = tcpServer.getClientSocket(clientId)
                    if (socket != null) {
                        logger.info("检测到新客户端连接: $clientId")
                        connectedClients[clientId] = socket

                        // 设置关闭处理器
                        socket.closeHandler {
                            logger.info("客户端断开连接: $clientId")
                            connectedClients.remove(clientId)
                            clientInfoMap.remove(clientId)
                        }
                    }
                }
            }

            // 检查已断开连接的客户端
            val disconnectedClients = connectedClients.keys.filter { !currentClientIds.contains(it) }
            disconnectedClients.forEach { clientId ->
                logger.info("客户端已断开连接: $clientId")
                connectedClients.remove(clientId)
                clientInfoMap.remove(clientId)
            }
        }
    }

    @After
    fun tearDown() {
        runBlocking {
            tcpServer.stop()
        }
        vertx.close()
    }

    /**
     * 测试启动服务器并等待客户端连接
     */
    @Test
    fun testStartServerAndWaitForConnection() {
        runBlocking {
            // 启动服务器
            val serverStarted = tcpServer.start()
            assertTrue(serverStarted, "服务器启动失败")

            logger.info("服务器已启动，监听端口: $testPort，等待客户端连接...")

            // 等待客户端连接（最多等待60秒）
            val connectionLatch = CountDownLatch(1)

            val connectionCheckTask = vertx.setPeriodic(1000) { timerId ->
                if (connectedClients.isNotEmpty()) {
                    logger.info("检测到客户端连接，共 ${connectedClients.size} 个客户端")
                    vertx.cancelTimer(timerId)
                    connectionLatch.countDown()
                }
            }

            val connected = connectionLatch.await(60, TimeUnit.SECONDS)
            if (!connected) {
                vertx.cancelTimer(connectionCheckTask)
                logger.warn("等待客户端连接超时")
            }

            assertTrue(connected, "没有客户端连接")
            assertTrue(connectedClients.isNotEmpty(), "连接的客户端列表为空")

            // 等待一段时间，确保收到并处理了客户端的初始数据
            delay(5000)

            // 打印已连接的客户端信息
            logger.info("已连接的客户端信息:")
            clientInfoMap.forEach { (clientId, info) ->
                logger.info("客户端ID: $clientId")
                logger.info("  MAC地址: ${info.macAddress}")
                logger.info("  IP地址: ${info.ipAddress}")
                logger.info("  分站序列号: ${info.stationId}")
                logger.info("  设备类型: ${info.deviceType}")
                logger.info("  固件版本: ${info.firmwareVersion}")
            }

            // 如果有连接的客户端，测试发送命令
            if (connectedClients.isNotEmpty()) {
                val clientId = connectedClients.keys.first()
                val socket = connectedClients[clientId]!!

                // 测试获取状态
                testGetStatus(socket, clientId)

                // 测试启动喷雾
                testStartSpray(socket, clientId)

                // 等待一段时间
                delay(5000)

                // 测试停止喷雾
                testStopSpray(socket, clientId)
            }
        }
    }

    /**
     * 测试获取状态命令
     */
    private suspend fun testGetStatus(socket: NetSocket, clientId: String) {
        logger.info("测试获取状态命令...")

        val statusLatch = CountDownLatch(1)
        val statusResult = AtomicReference<Int>()

        // 设置一次性状态处理器
        val originalHandler = tcpServer.getMessageHandler()
        tcpServer.setMessageHandler { msg, s ->
            // 调用原始处理器
            originalHandler(msg, s)

            // 添加详细日志，记录所有收到的消息
            val cmdCode = if (msg.body.size >= 2) {
                ((msg.body[0].toInt() and 0xFF) shl 8) or (msg.body[1].toInt() and 0xFF)
            } else {
                -1
            }

            logger.info("收到消息，源: ${msg.protocolHeader.src.toInt()}, 目标: ${msg.protocolHeader.des.toInt()}, 命令码: 0x${cmdCode.toString(16)}")

            // 检查是否为状态响应 - 修改检查条件，应该检查消息源是客户端
            if (msg.protocolHeader.src.toInt() == SprayConstants.SRC_CLIENT &&
                s.remoteAddress().host() == socket.remoteAddress().host()) {

                if (cmdCode == SprayConstants.CMD_GET_RELTIMESTATUS_RE) {
                    // 解析状态
                    val status = if (msg.body.size > 2) msg.body[2].toInt() and 0xFF else 0
                    statusResult.set(status)
                    logger.info("收到状态响应: $status")
                    statusLatch.countDown()
                }
            }
        }

        // 发送获取状态命令
        val getStatusCmd = sprayProtocolHandler.createCommand(
            SprayConstants.CMD_GET_RELTIMESTATUS,
            SprayConstants.SRC_SERVER,
            SprayConstants.DST_CLIENT,
            ByteArray(0)
        )
        val encodedCmd = protocolEncoder.encode(getStatusCmd)
        socket.write(Buffer.buffer(encodedCmd))

        // 添加日志确认命令已发送
        logger.info("已发送获取状态命令: 0x${SprayConstants.CMD_GET_RELTIMESTATUS.toString(16)}")

        // 尝试发送心跳命令作为备选方案，因为客户端可能更容易响应心跳
        delay(1000) // 等待1秒后发送心跳
        val heartbeatCmd = sprayProtocolHandler.createCommand(
            SprayConstants.CMD_HEARTBEAT,
            SprayConstants.SRC_SERVER,
            SprayConstants.DST_CLIENT,
            ByteArray(0)
        )
        val encodedHeartbeat = protocolEncoder.encode(heartbeatCmd)
        socket.write(Buffer.buffer(encodedHeartbeat))
        logger.info("已发送心跳命令作为备选: 0x${SprayConstants.CMD_HEARTBEAT.toString(16)}")

        // 等待响应 - 增加超时时间
        val received = statusLatch.await(15, TimeUnit.SECONDS)
        assertTrue(received, "未收到状态响应")

        // 恢复原始处理器
        tcpServer.setMessageHandler(originalHandler)

        // 验证状态
        val status = statusResult.get()
        assertNotNull(status, "状态为空")
        logger.info("设备状态: $status (${getStatusDescription(status)})")
    }

    /**
     * 测试启动喷雾命令
     */
    private suspend fun testStartSpray(socket: NetSocket, clientId: String) {
        logger.info("测试启动喷雾命令...")

        val responseLatch = CountDownLatch(1)
        val responseSuccess = AtomicReference<Boolean>()

        // 设置一次性响应处理器
        val originalHandler = tcpServer.getMessageHandler()
        tcpServer.setMessageHandler { msg, s ->
            // 调用原始处理器
            originalHandler(msg, s)

            // 检查是否为启动喷雾响应
            if (msg.protocolHeader.src.toInt() == SprayConstants.SRC_SERVER &&
                s.remoteAddress().host() == socket.remoteAddress().host()) {

                val cmdCode = ((msg.body[0].toInt() and 0xFF) shl 8) or (msg.body[1].toInt() and 0xFF)
                if (cmdCode == SprayConstants.CMD_START_SPRAY_RE) {
                    // 解析响应
                    val result = msg.body[2].toInt() and 0xFF
                    responseSuccess.set(result == 0) // 假设0表示成功
                    responseLatch.countDown()
                }
            }
        }

        // 发送启动喷雾命令
        val startSprayCmd = sprayProtocolHandler.createCommand(
            SprayConstants.CMD_START_SPRAY,
            SprayConstants.SRC_SERVER,
            SprayConstants.DST_CLIENT,
            ByteArray(0)
        )
        val encodedCmd = protocolEncoder.encode(startSprayCmd)
        socket.write(Buffer.buffer(encodedCmd))

        // 等待响应
        val received = responseLatch.await(5, TimeUnit.SECONDS)
        assertTrue(received, "未收到启动喷雾响应")

        // 恢复原始处理器
        tcpServer.setMessageHandler(originalHandler)

        // 验证响应
        val success = responseSuccess.get()
        assertTrue(success, "启动喷雾失败")
        logger.info("启动喷雾成功")
    }

    /**
     * 测试停止喷雾命令
     */
    private suspend fun testStopSpray(socket: NetSocket, clientId: String) {
        logger.info("测试停止喷雾命令...")

        val responseLatch = CountDownLatch(1)
        val responseSuccess = AtomicReference<Boolean>()

        // 设置一次性响应处理器
        val originalHandler = tcpServer.getMessageHandler()
        tcpServer.setMessageHandler { msg, s ->
            // 调用原始处理器
            originalHandler(msg, s)

            // 检查是否为停止喷雾响应
            if (msg.protocolHeader.src.toInt() == SprayConstants.SRC_SERVER &&
                s.remoteAddress().host() == socket.remoteAddress().host()) {

                val cmdCode = ((msg.body[0].toInt() and 0xFF) shl 8) or (msg.body[1].toInt() and 0xFF)
                if (cmdCode == SprayConstants.CMD_STOP_SPRAY_RE) {
                    // 解析响应
                    val result = msg.body[2].toInt() and 0xFF
                    responseSuccess.set(result == 0) // 假设0表示成功
                    responseLatch.countDown()
                }
            }
        }

        // 发送停止喷雾命令
        val stopSprayCmd = sprayProtocolHandler.createCommand(
            SprayConstants.CMD_STOP_SPRAY,
            SprayConstants.SRC_SERVER,
            SprayConstants.DST_CLIENT,
            ByteArray(0)
        )
        val encodedCmd = protocolEncoder.encode(stopSprayCmd)
        socket.write(Buffer.buffer(encodedCmd))

        // 等待响应
        val received = responseLatch.await(5, TimeUnit.SECONDS)
        assertTrue(received, "未收到停止喷雾响应")

        // 恢复原始处理器
        tcpServer.setMessageHandler(originalHandler)

        // 验证响应
        val success = responseSuccess.get()
        assertTrue(success, "停止喷雾失败")
        logger.info("停止喷雾成功")
    }

    /**
     * 处理客户端消息
     */
    private fun processClientMessage(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"

        try {
            // 解析命令码
            val cmdCode = ((msg.body[0].toInt() and 0xFF) shl 8) or (msg.body[1].toInt() and 0xFF)

            logger.info("收到客户端 $clientId 的消息，命令码: 0x${cmdCode.toString(16)}")

            // 打印完整的消息内容，帮助调试
            logger.info("收到完整消息内容: ${hexUtils.bytesToHexString(msg.body)}")

            when (cmdCode) {
                // 处理客户端注册信息
                SprayConstants.CMD_REGISTER -> {
                    processRegisterMessage(msg, socket, clientId)
                }

                // 处理心跳消息
                SprayConstants.CMD_HEARTBEAT -> {
                    processHeartbeatMessage(msg, socket, clientId)
                }

                // 处理状态上报
                SprayConstants.CMD_REPORT_STATUS -> {
                    processStatusReport(msg, socket, clientId)
                }

                // 处理状态响应
                SprayConstants.CMD_GET_RELTIMESTATUS_RE -> {
                    logger.info("收到状态响应命令: 0x${cmdCode.toString(16)}")
                    // 解析状态
                    if (msg.body.size > 2) {
                        val status = msg.body[2].toInt() and 0xFF
                        logger.info("设备状态: $status (${getStatusDescription(status)})")
                    }
                }

                // 其他命令...
                0x0201 -> {
                    logger.info("收到心跳命令 0x0201，尝试解析")
                    // 这可能是客户端的心跳命令，尝试响应
                    processHeartbeatMessage(msg, socket, clientId)

                    // 同时发送获取状态命令
                    val getStatusCmd = sprayProtocolHandler.createCommand(
                        SprayConstants.CMD_GET_RELTIMESTATUS,
                        SprayConstants.SRC_SERVER,
                        SprayConstants.DST_CLIENT,
                        ByteArray(0)
                    )
                    val encodedCmd = protocolEncoder.encode(getStatusCmd)
                    socket.write(Buffer.buffer(encodedCmd))
                    logger.info("已发送获取状态命令: 0x${SprayConstants.CMD_GET_RELTIMESTATUS.toString(16)}")
                }

                // 其他命令...
                else -> {
                    logger.info("收到未处理的命令码: 0x${cmdCode.toString(16)}")
                }
            }
        } catch (e: Exception) {
            logger.error("处理客户端消息时出错", e)
        }
    }

    /**
     * 处理注册消息
     */
    private fun processRegisterMessage(msg: ProtocolMsg, socket: NetSocket, clientId: String) {
        try {
            // 假设注册消息格式如下：
            // 命令码(2字节) + MAC地址(6字节) + 分站序列号(4字节) + 设备类型(1字节) + 固件版本(2字节)

            if (msg.body.size < 15) {
                logger.warn("注册消息格式不正确，长度不足")
                return
            }

            // 解析MAC地址
            val macBytes = ByteArray(6)
            System.arraycopy(msg.body, 2, macBytes, 0, 6)
            val macAddress = macBytes.joinToString(":") { String.format("%02X", it) }

            // 解析分站序列号
            val stationIdBytes = ByteArray(4)
            System.arraycopy(msg.body, 8, stationIdBytes, 0, 4)
            val stationId = stationIdBytes.joinToString("") { String.format("%02X", it) }

            // 解析设备类型
            val deviceType = msg.body[12].toInt() and 0xFF

            // 解析固件版本
            val firmwareVersionMajor = msg.body[13].toInt() and 0xFF
            val firmwareVersionMinor = msg.body[14].toInt() and 0xFF
            val firmwareVersion = "$firmwareVersionMajor.$firmwareVersionMinor"

            // 存储客户端信息
            val clientInfo = ClientInfo(
                macAddress = macAddress,
                ipAddress = socket.remoteAddress().host(),
                stationId = stationId,
                deviceType = deviceType,
                firmwareVersion = firmwareVersion
            )
            clientInfoMap[clientId] = clientInfo

            logger.info("客户端 $clientId 注册信息解析成功:")
            logger.info("  MAC地址: $macAddress")
            logger.info("  IP地址: ${socket.remoteAddress().host()}")
            logger.info("  分站序列号: $stationId")
            logger.info("  设备类型: $deviceType")
            logger.info("  固件版本: $firmwareVersion")

            // 发送注册响应
            sendRegisterResponse(socket, true)
        } catch (e: Exception) {
            logger.error("解析注册消息时出错", e)
            sendRegisterResponse(socket, false)
        }
    }

    /**
     * 发送注册响应
     */
    private fun sendRegisterResponse(socket: NetSocket, success: Boolean) {
        // 创建响应数据
        val responseData = ByteArray(3)
        // 命令码
        responseData[0] = ((SprayConstants.CMD_REGISTER_RE shr 8) and 0xFF).toByte()
        responseData[1] = (SprayConstants.CMD_REGISTER_RE and 0xFF).toByte()
        // 结果码
        responseData[2] = if (success) 0 else 1

        // 创建响应消息
        val responseMsg = sprayProtocolHandler.createCommand(
            SprayConstants.CMD_REGISTER_RE,
            SprayConstants.SRC_SERVER,
            SprayConstants.DST_CLIENT,
            ByteArray(1) { if (success) 0 else 1 }
        )

        // 编码并发送
        val encodedResponse = protocolEncoder.encode(responseMsg)
        socket.write(Buffer.buffer(encodedResponse))

        logger.info("已发送注册响应: ${if (success) "成功" else "失败"}")
    }

    /**
     * 处理心跳消息
     */
    private fun processHeartbeatMessage(msg: ProtocolMsg, socket: NetSocket, clientId: String) {
        logger.info("收到客户端 $clientId 的心跳消息")

        try {
            // 发送心跳响应
            val heartbeatResponse = sprayProtocolHandler.createCommand(
                SprayConstants.CMD_HEARTBEAT_RE,
                SprayConstants.SRC_SERVER,
                SprayConstants.DST_CLIENT,
                ByteArray(0)
            )
            val encodedResponse = protocolEncoder.encode(heartbeatResponse)
            socket.write(Buffer.buffer(encodedResponse))

            logger.info("已发送心跳响应")

            // 同时发送一个获取状态命令，利用心跳时机获取状态
            val getStatusCmd = sprayProtocolHandler.createCommand(
                SprayConstants.CMD_GET_RELTIMESTATUS,
                SprayConstants.SRC_SERVER,
                SprayConstants.DST_CLIENT,
                ByteArray(0)
            )
            val encodedCmd = protocolEncoder.encode(getStatusCmd)
            socket.write(Buffer.buffer(encodedCmd))
            logger.info("已在心跳响应后发送获取状态命令")
        } catch (e: Exception) {
            logger.error("发送心跳响应时出错", e)
        }
    }

    /**
     * 处理状态上报
     */
    private fun processStatusReport(msg: ProtocolMsg, socket: NetSocket, clientId: String) {
        try {
            // 假设状态上报消息格式如下：
            // 命令码(2字节) + 状态(1字节) + 温度(2字节) + 湿度(2字节) + 电池电量(1字节)

            if (msg.body.size < 8) {
                logger.warn("状态上报消息格式不正确，长度不足")
                return
            }

            // 解析状态
            val status = msg.body[2].toInt() and 0xFF

            // 解析温度（假设是16位有符号整数，单位0.1℃）
            val tempRaw = ((msg.body[3].toInt() and 0xFF) shl 8) or (msg.body[4].toInt() and 0xFF)
            val temperature = tempRaw / 10.0

            // 解析湿度（假设是16位无符号整数，单位0.1%）
            val humidityRaw = ((msg.body[5].toInt() and 0xFF) shl 8) or (msg.body[6].toInt() and 0xFF)
            val humidity = humidityRaw / 10.0

            // 解析电池电量
            val battery = msg.body[7].toInt() and 0xFF

            logger.info("客户端 $clientId 状态上报:")
            logger.info("  状态: $status (${getStatusDescription(status)})")
            logger.info("  温度: $temperature ℃")
            logger.info("  湿度: $humidity %")
            logger.info("  电池电量: $battery %")

            // 发送状态上报响应
            val statusResponse = sprayProtocolHandler.createCommand(
                SprayConstants.CMD_REPORT_STATUS_RE,
                SprayConstants.SRC_SERVER,
                SprayConstants.DST_CLIENT,
                ByteArray(1) { 0 } // 0表示成功
            )
            val encodedResponse = protocolEncoder.encode(statusResponse)
            socket.write(Buffer.buffer(encodedResponse))

            logger.info("已发送状态上报响应")
        } catch (e: Exception) {
            logger.error("解析状态上报消息时出错", e)
        }
    }

    /**
     * 获取状态描述
     */
    private fun getStatusDescription(status: Int): String {
        return when (status) {
            SprayConstants.STATUS_OFFLINE -> "离线"
            SprayConstants.STATUS_ONLINE -> "在线"
            SprayConstants.STATUS_SPRAYING -> "喷雾中"
            SprayConstants.STATUS_ERROR -> "错误"
            else -> "未知状态($status)"
        }
    }

    /**
     * 客户端信息数据类
     */
    data class ClientInfo(
        val macAddress: String,
        val ipAddress: String,
        val stationId: String,
        val deviceType: Int,
        val firmwareVersion: String
    )
}