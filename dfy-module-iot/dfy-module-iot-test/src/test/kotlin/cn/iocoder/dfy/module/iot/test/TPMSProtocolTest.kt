package cn.iocoder.dfy.module.iot.test

import cn.iocoder.dfy.module.iot.test.protocol.TPMSConstants
import cn.iocoder.dfy.module.iot.test.protocol.TPMSProtocolHandler
import cn.iocoder.dfy.module.iot.test.utils.NetworkUtils
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetClient
import io.vertx.core.net.NetClientOptions
import io.vertx.kotlin.coroutines.await
import io.vertx.kotlin.coroutines.coAwait
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.slf4j.LoggerFactory
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * TPMS协议测试
 *
 * 该类通过模拟使用协议的客户端-服务器通信来测试TPMS协议实现。
 *
 * @author lwc
 * @date 2023-07-05
 */
class TPMSProtocolTest {

    private val logger = LoggerFactory.getLogger(TPMSProtocolTest::class.java)
    private lateinit var vertx: Vertx
    private lateinit var networkUtils: NetworkUtils
    private lateinit var protocolHandler: TPMSProtocolHandler
    private val testPort = 36750
    private val testHost = "0.0.0.0"

    @Before
    fun setUp() {
        vertx = Vertx.vertx()
        networkUtils = NetworkUtils(vertx)
        protocolHandler = TPMSProtocolHandler()
    }

    @After
    fun tearDown() {
        vertx.close()
    }

    /**
     * 测试基本协议消息创建和解析
     */
    @Test
    fun testProtocolBasics() {
        // 创建带有心跳命令的标准消息
        val heartbeatMsg = protocolHandler.createStandardMessage(TPMSConstants.CMD_HEARTBEAT)

        // 解析命令码
        val commandCode = protocolHandler.parseCommandCode(heartbeatMsg)

        // 验证命令码是否正确设置和解析
        assertNotNull(commandCode)
        assertEquals(TPMSConstants.CMD_HEARTBEAT, commandCode)

        // 创建对心跳的响应
        val response = protocolHandler.processMessage(heartbeatMsg)

        // 验证是否创建了响应
        assertNotNull(response)

        // 解析响应命令码
        val responseCode = response?.let { protocolHandler.parseCommandCode(it) }

        // 验证响应是否具有正确的命令码
        assertNotNull(responseCode)
        assertEquals(TPMSConstants.CMD_HEARTBEAT_RE, responseCode)
    }

    /**
     * 测试通过TCP的协议通信
     */
    @Test
    fun testProtocolCommunication() {
        // 使用runBlocking来处理协程
        runBlocking {
            // 启动一个处理TPMS协议消息的服务器
            val serverLatch = CountDownLatch(1)
            var receivedCommandCode: Int? = null

            // 启动服务器
            val serverCloseHandler = vertx.promise()
            networkUtils.startPassiveScan(testPort, testHost) { _, socket ->
                // 设置消息处理器
                socket.handler { buffer ->
                    val data = buffer.bytes
                    logger.info("服务器接收到长度为: ${data.size} 的数据")

                    // 解析命令码
                    receivedCommandCode = protocolHandler.parseCommandCode(data)
                    logger.info("接收到的命令码: $receivedCommandCode")

                    // 处理消息并发送响应
                    val response = protocolHandler.processMessage(data)
                    if (response != null) {
                        socket.write(Buffer.buffer(response))
                    }
                }

                // 设置关闭处理器
                socket.closeHandler {
                    logger.info("服务器连接已关闭")
                }

                // 设置异常处理器
                socket.exceptionHandler { e ->
                    logger.error("服务器连接异常", e)
                    serverCloseHandler.fail(e)
                }

                serverLatch.countDown()
            }

            // 等待服务器启动
            assertTrue(serverLatch.await(30, TimeUnit.SECONDS), "服务器启动超时")

            try {
                // 创建客户端并连接到服务器
                val client = createNetClient()
                val socket = client.connect(testPort, testHost).await()

                try {
                    // 创建心跳消息
                    val heartbeatMsg = protocolHandler.createStandardMessage(TPMSConstants.CMD_HEARTBEAT)

                    // 发送消息并等待响应
                    val responseLatch = CountDownLatch(1)
                    var responseCommandCode: Int? = null

                    socket.handler { buffer ->
                        val responseData = buffer.bytes
                        logger.info("客户端接收到长度为: ${responseData.size} 的响应")

                        // 解析响应命令码
                        responseCommandCode = protocolHandler.parseCommandCode(responseData)
                        logger.info("响应命令码: $responseCommandCode")

                        responseLatch.countDown()
                    }

                    // 设置异常处理器
                    socket.exceptionHandler { e ->
                        logger.error("客户端连接异常", e)
                        responseLatch.countDown() // 确保不会永久等待
                    }

                    // 发送心跳消息
                    socket.write(Buffer.buffer(heartbeatMsg))

                    // 等待响应
                    assertTrue(responseLatch.await(5, TimeUnit.SECONDS), "响应超时")

                    // 验证命令码
                    assertEquals(TPMSConstants.CMD_HEARTBEAT, receivedCommandCode, "服务器接收到的命令码不匹配")
                    assertEquals(TPMSConstants.CMD_HEARTBEAT_RE, responseCommandCode, "客户端接收到的响应命令码不匹配")
                } finally {
                    // 清理客户端资源
                    socket.close()
                    client.close()
                }
            } finally {
                // 确保资源被释放
                vertx.cancelTimer(0) // 触发事件循环，确保所有挂起的操作完成
            }
        }
    }

    private fun Unit.fail(e: Throwable) {}

    private fun Vertx.promise(): io.vertx.core.Promise<Unit> {
        return io.vertx.core.Promise.promise()
    }

    /**
     * 测试版本查询命令
     */
    @Test
    fun testVersionQuery() {
        runBlocking {
            // 启动一个处理TPMS协议消息的服务器
            val serverLatch = CountDownLatch(1)

            // 启动服务器
            networkUtils.startPassiveScan(testPort, testHost) { _, socket ->
                // 设置消息处理器
                socket.handler { buffer ->
                    val data = buffer.bytes

                    // 处理消息并发送响应
                    val response = protocolHandler.processMessage(data)
                    logger.info("服务器发送响应: $response")
                    if (response != null) {
                        socket.write(Buffer.buffer(response))
                    }
                }

                // 设置异常处理器
                socket.exceptionHandler { e ->
                    logger.error("服务器连接异常", e)
                }

                serverLatch.countDown()
            }

            // 等待服务器启动
            assertTrue(serverLatch.await(30, TimeUnit.SECONDS), "服务器启动超时")

            try {
                // 创建客户端并连接到服务器
                val client = createNetClient()
                val socket = client.connect(testPort, testHost).coAwait()

                try {
                    // 创建版本查询消息
                    val versionMsg = protocolHandler.createStandardMessage(TPMSConstants.CMD_VERSION)

                    // 发送消息并等待响应
                    val responseLatch = CountDownLatch(1)
                    var responseCommandCode: Int? = null

                    socket.handler { buffer ->
                        val responseData = buffer.bytes

                        // 解析响应命令码
                        responseCommandCode = protocolHandler.parseCommandCode(responseData)

                        responseLatch.countDown()
                    }

                    // 设置异常处理器
                    socket.exceptionHandler { e ->
                        logger.error("客户端连接异常", e)
                        responseLatch.countDown() // 确保不会永久等待
                    }

                    // 发送版本查询消息
                    socket.write(Buffer.buffer(versionMsg))

                    // 等待响应
                    assertTrue(responseLatch.await(5, TimeUnit.SECONDS), "响应超时")

                    // 验证响应命令码
                    assertEquals(TPMSConstants.CMD_VERSION_RE, responseCommandCode, "响应命令码不匹配")
                } finally {
                    // 清理客户端资源
                    socket.close()
                    client.close()
                }
            } finally {
                // 确保资源被释放
                vertx.cancelTimer(0) // 触发事件循环，确保所有挂起的操作完成
            }
        }
    }

    /**
     * 测试状态查询命令
     */
    @Test
    fun testStatusQuery() {
        runBlocking {
            // 启动一个处理TPMS协议消息的服务器
            val serverLatch = CountDownLatch(1)

            // 启动服务器
            networkUtils.startPassiveScan(testPort, testHost) { _, socket ->
                // 设置消息处理器
                socket.handler { buffer ->
                    val data = buffer.bytes

                    // 处理消息并发送响应
                    val response = protocolHandler.processMessage(data)
                    if (response != null) {
                        socket.write(Buffer.buffer(response))
                    }
                }

                // 设置异常处理器
                socket.exceptionHandler { e ->
                    logger.error("服务器连接异常", e)
                }

                serverLatch.countDown()
            }

            // 等待服务器启动
            assertTrue(serverLatch.await(30, TimeUnit.SECONDS), "服务器启动超时")

            try {
                // 创建客户端并连接到服务器
                val client = createNetClient()
                val socket = client.connect(testPort, testHost).await()

                try {
                    // 创建状态查询消息
                    val statusMsg = protocolHandler.createStandardMessage(TPMSConstants.CMD_GET_RELTIMESTATUS)

                    // 发送消息并等待响应
                    val responseLatch = CountDownLatch(1)
                    var responseCommandCode: Int? = null

                    socket.handler { buffer ->
                        val responseData = buffer.bytes

                        // 解析响应命令码
                        responseCommandCode = protocolHandler.parseCommandCode(responseData)

                        responseLatch.countDown()
                    }

                    // 设置异常处理器
                    socket.exceptionHandler { e ->
                        logger.error("客户端连接异常", e)
                        responseLatch.countDown() // 确保不会永久等待
                    }

                    // 发送状态查询消息
                    socket.write(Buffer.buffer(statusMsg))

                    // 等待响应
                    assertTrue(responseLatch.await(5, TimeUnit.SECONDS), "响应超时")

                    // 验证响应命令码
                    assertEquals(TPMSConstants.CMD_GET_RELTIMESTATUS_RE, responseCommandCode, "响应命令码不匹配")
                } finally {
                    // 清理客户端资源
                    socket.close()
                    client.close()
                }
            } finally {
                // 确保资源被释放
                vertx.cancelTimer(0) // 触发事件循环，确保所有挂起的操作完成
            }
        }
    }

    /**
     * 创建具有默认选项的新NetClient
     */
    private fun createNetClient(): NetClient {
        val options = NetClientOptions()
            .setConnectTimeout(5000)
            .setReconnectAttempts(0)

        return vertx.createNetClient(options)
    }
}