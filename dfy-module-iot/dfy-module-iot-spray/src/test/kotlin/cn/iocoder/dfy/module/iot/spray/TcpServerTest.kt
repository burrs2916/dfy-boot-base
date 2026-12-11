package cn.iocoder.dfy.module.iot.spray

import cn.iocoder.dfy.module.iot.spray.client.SprayClient
import cn.iocoder.dfy.module.iot.spray.processor.MessageProcessor
import cn.iocoder.dfy.module.iot.spray.protocol.generic.LoggingDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolEncoder
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayConstants
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayProtocolHandler
import cn.iocoder.dfy.module.iot.spray.server.TcpServer
import cn.iocoder.dfy.module.iot.spray.utils.HexUtils
import io.vertx.core.Vertx
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.slf4j.LoggerFactory
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * TCP服务器测试
 * 
 * 测试TCP服务器的启动、连接处理和消息处理功能
 * 
 * @author lwc
 * @date 2023-07-05
 */
class TcpServerTest {
    
    private val logger = LoggerFactory.getLogger(TcpServerTest::class.java)
    private lateinit var vertx: Vertx
    private lateinit var protocolDecoder: ProtocolDecoder
    private lateinit var protocolEncoder: ProtocolEncoder
    private lateinit var loggingDecoder: LoggingDecoder
    private lateinit var sprayProtocolHandler: SprayProtocolHandler
    private lateinit var hexUtils: HexUtils
    private lateinit var messageProcessor: MessageProcessor
    private lateinit var tcpServer: TcpServer
    private lateinit var sprayClient: SprayClient
    
    private val testPort = 36750
    private val testHost = "localhost"
    
    @Before
    fun setUp() {
        vertx = Vertx.vertx()
        protocolDecoder = ProtocolDecoder()
        protocolEncoder = ProtocolEncoder()
        loggingDecoder = LoggingDecoder()
        sprayProtocolHandler = SprayProtocolHandler()
        hexUtils = HexUtils()
        messageProcessor = MessageProcessor(sprayProtocolHandler, hexUtils)
        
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
            messageProcessor.processMessage(msg, socket)
        }
        
        // 创建喷雾客户端
//        sprayClient = SprayClient(
//            vertx = vertx,
//            protocolDecoder = protocolDecoder,
//            protocolEncoder = protocolEncoder,
//            sprayProtocolHandler = sprayProtocolHandler,
//            loggingDecoder = loggingDecoder,
//            enableLogging = true
//        )
    }
    
    @After
    fun tearDown() {
        runBlocking {
            tcpServer.stop()
            sprayClient.disconnect()
        }
        vertx.close()
    }


    
    /**
     * 测试服务器启动和客户端连接
     */
    @Test
    fun testServerStartAndClientConnect() {
        runBlocking {
            // 启动服务器
            val serverStarted = tcpServer.start()
            assertTrue(serverStarted, "服务器启动失败")
            
            // 连接客户端
            val clientConnected = sprayClient.connect(testHost, testPort)
            assertTrue(clientConnected, "客户端连接失败")
            
            // 等待一段时间，确保连接稳定
            TimeUnit.SECONDS.sleep(1)
            
            // 验证客户端连接状态
            assertTrue(sprayClient.isConnected(), "客户端连接状态不正确")
            
            // 验证服务器客户端数量
            assertEquals(1, tcpServer.getClientCount(), "服务器客户端数量不正确")
        }
    }
    
    /**
     * 测试心跳消息
     */
    @Test
    fun testHeartbeat() {
        runBlocking {
            // 启动服务器
            tcpServer.start()
            
            // 连接客户端
            sprayClient.connect(testHost, testPort)
            
            // 发送心跳消息
            val response = sprayClient.sendHeartbeat()
            
            // 验证响应
            assertNotNull(response, "心跳响应为空")
            response?.let { assertTrue(it.size >= 2, "心跳响应长度不正确") }
            
            // 解析响应命令码
            val responseCode = response?.get(0)?.let { ((it.toInt() and 0xFF) shl 8) or (response[1].toInt() and 0xFF) }
            assertEquals(SprayConstants.CMD_HEARTBEAT_RE, responseCode, "心跳响应命令码不正确")
        }
    }
    
    /**
     * 测试获取状态消息
     */
    @Test
    fun testGetStatus() {
        runBlocking {
            // 启动服务器
            tcpServer.start()
            
            // 连接客户端
            sprayClient.connect(testHost, testPort)
            
            // 设置状态监听器
            val statusLatch = CountDownLatch(1)
            var receivedStatus: Int? = null
            
            messageProcessor.setDeviceStatusListener { clientId, status ->
                receivedStatus = status
                statusLatch.countDown()
            }
            
            // 发送获取状态消息
            val response = sprayClient.getStatus()
            
            // 验证响应
            assertNotNull(response, "状态响应为空")
            response?.let { assertTrue(it.size >= 3, "状态响应长度不正确") }
            
            // 解析响应命令码
            val responseCode = response?.get(0)?.let { ((it.toInt() and 0xFF) shl 8) or (response[1].toInt() and 0xFF) }
            assertEquals(SprayConstants.CMD_GET_RELTIMESTATUS_RE, responseCode, "状态响应命令码不正确")
            
            // 等待状态监听器被调用
            assertTrue(statusLatch.await(5, TimeUnit.SECONDS), "状态监听器未被调用")
            
            // 验证接收到的状态
            assertNotNull(receivedStatus, "接收到的状态为空")
            assertEquals(SprayConstants.STATUS_SPRAYING, receivedStatus, "接收到的状态不正确")
        }
    }
    
    /**
     * 测试启动和停止喷雾
     */
    @Test
    fun testStartAndStopSpray() {
        runBlocking {
            // 启动服务器
            tcpServer.start()
            
            // 连接客户端
            sprayClient.connect(testHost, testPort)
            
            // 发送启动喷雾消息
            val startResponse = sprayClient.startSpray()
            
            // 验证响应
            assertNotNull(startResponse, "启动喷雾响应为空")
            startResponse?.let { assertTrue(it.size >= 2, "启动喷雾响应长度不正确") }
            
            // 解析响应命令码
            val startResponseCode = startResponse?.get(0)?.let { ((it.toInt() and 0xFF) shl 8) or (startResponse[1].toInt() and 0xFF) }
            assertEquals(SprayConstants.CMD_START_SPRAY_RE, startResponseCode, "启动喷雾响应命令码不正确")
            
            // 发送停止喷雾消息
            val stopResponse = sprayClient.stopSpray()
            
            // 验证响应
            assertNotNull(stopResponse, "停止喷雾响应为空")
            stopResponse?.let { assertTrue(it.size >= 2, "停止喷雾响应长度不正确") }
            
            // 解析响应命令码
            val stopResponseCode = stopResponse?.get(0)?.let { ((it.toInt() and 0xFF) shl 8) or (stopResponse[1].toInt() and 0xFF) }
            assertEquals(SprayConstants.CMD_STOP_SPRAY_RE, stopResponseCode, "停止喷雾响应命令码不正确")
        }
    }
    
    /**
     * 测试设置和获取喷雾参数
     */
    @Test
    fun testSetAndGetSprayParams() {
        runBlocking {
            // 启动服务器
            tcpServer.start()
            
            // 连接客户端
            sprayClient.connect(testHost, testPort)
            
            // 设置参数监听器
            val paramsLatch = CountDownLatch(1)
            var receivedParams: Map<String, Any>? = null
            
            messageProcessor.setSprayParamsListener { clientId, params ->
                receivedParams = params
                paramsLatch.countDown()
            }
            
            // 发送设置参数消息
            val setResponse = sprayClient.setSprayParams(
                intensity = 50,
                interval = 300,
                duration = 60,
                temperatureThreshold = 25.5f,
                humidityThreshold = 40,
                autoMode = true
            )
            
            // 验证响应
            assertNotNull(setResponse, "设置参数响应为空")
            setResponse?.let { assertTrue(it.size >= 2, "设置参数响应长度不正确") }
            
            // 解析响应命令码
            val setResponseCode = setResponse?.get(0)?.let { ((it.toInt() and 0xFF) shl 8) or (setResponse[1].toInt() and 0xFF) }
            assertEquals(SprayConstants.CMD_SET_SPRAY_PARAMS_RE, setResponseCode, "设置参数响应命令码不正确")
            
            // 等待参数监听器被调用
            assertTrue(paramsLatch.await(5, TimeUnit.SECONDS), "参数监听器未被调用")
            
            // 验证接收到的参数
            assertNotNull(receivedParams, "接收到的参数为空")
            assertEquals(50, receivedParams?.get("intensity"), "喷雾强度不正确")
            assertEquals(300, receivedParams?.get("interval"), "喷雾间隔不正确")
            assertEquals(60, receivedParams?.get("duration"), "喷雾持续时间不正确")
            assertEquals(25.5f, receivedParams?.get("temperatureThreshold"), "温度阈值不正确")
            assertEquals(40, receivedParams?.get("humidityThreshold"), "湿度阈值不正确")
            assertEquals(true, receivedParams?.get("autoMode"), "自动模式不正确")
            
            // 发送获取参数消息
            val getResponse = sprayClient.getSprayParams()
            
            // 验证响应
            assertNotNull(getResponse, "获取参数响应为空")
            getResponse?.let { assertTrue(it.size >= 2, "获取参数响应长度不正确") }
            
            // 解析响应命令码
            val getResponseCode = getResponse?.get(0)?.let { ((it.toInt() and 0xFF) shl 8) or (getResponse[1].toInt() and 0xFF) }
            assertEquals(SprayConstants.CMD_GET_SPRAY_PARAMS_RE, getResponseCode, "获取参数响应命令码不正确")
        }
    }
    
    /**
     * 测试多客户端连接
     */
    @Test
    fun testMultipleClients() {
        runBlocking {
            // 启动服务器
            tcpServer.start()
            
            // 创建第二个客户端
            val sprayClient2 = SprayClient(
                vertx = vertx,
                protocolDecoder = protocolDecoder,
                protocolEncoder = protocolEncoder,
                sprayProtocolHandler = sprayProtocolHandler,
                loggingDecoder = loggingDecoder,
                enableLogging = true
            )
            
            try {
                // 连接两个客户端
                sprayClient.connect(testHost, testPort)
                sprayClient2.connect(testHost, testPort)
                
                // 等待一段时间，确保连接稳定
                TimeUnit.SECONDS.sleep(1)
                
                // 验证服务器客户端数量
                assertEquals(2, tcpServer.getClientCount(), "服务器客户端数量不正确")
                
                // 两个客户端都发送心跳消息
                val response1 = sprayClient.sendHeartbeat()
                val response2 = sprayClient2.sendHeartbeat()
                
                // 验证两个响应
                assertNotNull(response1, "客户端1心跳响应为空")
                assertNotNull(response2, "客户端2心跳响应为空")
                
                // 解析响应命令码
                val responseCode1 = response1?.get(0)?.let { ((it.toInt() and 0xFF) shl 8) or (response1[1].toInt() and 0xFF) }
                val responseCode2 = response2?.get(0)?.let { ((it.toInt() and 0xFF) shl 8) or (response2[1].toInt() and 0xFF) }
                
                assertEquals(SprayConstants.CMD_HEARTBEAT_RE, responseCode1, "客户端1心跳响应命令码不正确")
                assertEquals(SprayConstants.CMD_HEARTBEAT_RE, responseCode2, "客户端2心跳响应命令码不正确")
            } finally {
                // 断开第二个客户端连接
                sprayClient2.disconnect()
            }
        }
    }
    
    /**
     * 测试服务器广播消息
     */
    @Test
    fun testBroadcastMessage() {
        runBlocking {
            // 启动服务器
            tcpServer.start()
            
            // 创建第二个客户端
            val sprayClient2 = SprayClient(
                vertx = vertx,
                protocolDecoder = protocolDecoder,
                protocolEncoder = protocolEncoder,
                sprayProtocolHandler = sprayProtocolHandler,
                loggingDecoder = loggingDecoder,
                enableLogging = true
            )
            
            try {
                // 连接两个客户端
                sprayClient.connect(testHost, testPort)
                sprayClient2.connect(testHost, testPort)
                
                // 等待一段时间，确保连接稳定
                TimeUnit.SECONDS.sleep(1)
                
                // 创建广播消息
                val broadcastMsg = sprayProtocolHandler.createStandardMessage(SprayConstants.CMD_HEARTBEAT)
                
                // 广播消息
                val successCount = tcpServer.broadcastMessage(broadcastMsg)
                
                // 验证广播结果
                assertEquals(2, successCount, "广播消息成功数量不正确")
            } finally {
                // 断开第二个客户端连接
                sprayClient2.disconnect()
            }
        }
    }
    
    /**
     * 测试客户端断开连接
     */
    @Test
    fun testClientDisconnect() {
        runBlocking {
            // 启动服务器
            tcpServer.start()
            
            // 连接客户端
            sprayClient.connect(testHost, testPort)
            
            // 等待一段时间，确保连接稳定
            TimeUnit.SECONDS.sleep(1)
            
            // 验证服务器客户端数量
            assertEquals(1, tcpServer.getClientCount(), "服务器客户端数量不正确")
            
            // 断开客户端连接
            sprayClient.disconnect()
            
            // 等待一段时间，确保连接断开
            TimeUnit.SECONDS.sleep(1)
            
            // 验证服务器客户端数量
            assertEquals(0, tcpServer.getClientCount(), "服务器客户端数量不正确")
        }
    }
    
    /**
     * 测试服务器断开客户端连接
     */
    @Test
    fun testServerDisconnectClient() {
        runBlocking {
            // 启动服务器
            tcpServer.start()
            
            // 连接客户端
            sprayClient.connect(testHost, testPort)
            
            // 等待一段时间，确保连接稳定
            TimeUnit.SECONDS.sleep(1)
            
            // 获取客户端ID
            val clientId = tcpServer.getClientIds().first()
            
            // 服务器断开客户端连接
            val disconnected = tcpServer.disconnectClient(clientId)
            assertTrue(disconnected, "断开客户端连接失败")
            
            // 等待一段时间，确保连接断开
            TimeUnit.SECONDS.sleep(1)
            
            // 验证服务器客户端数量
            assertEquals(0, tcpServer.getClientCount(), "服务器客户端数量不正确")
            
            // 验证客户端连接状态
            assertTrue(!sprayClient.isConnected(), "客户端连接状态不正确")
        }
    }
}