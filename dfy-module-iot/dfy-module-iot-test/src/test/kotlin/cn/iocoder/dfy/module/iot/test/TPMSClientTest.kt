package cn.iocoder.dfy.module.iot.test

import cn.iocoder.dfy.module.iot.test.client.TPMSClient
import cn.iocoder.dfy.module.iot.test.protocol.TPMSConstants
import cn.iocoder.dfy.module.iot.test.protocol.TPMSProtocolHandler
import cn.iocoder.dfy.module.iot.test.utils.NetworkUtils
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.slf4j.LoggerFactory
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * TPMS客户端测试
 *
 * 该类通过连接到模拟服务器并发送各种命令来测试TPMSClient实现。
 *
 * @author lwc
 * @date 2023-07-05
 */
class TPMSClientTest {

    private val logger = LoggerFactory.getLogger(TPMSClientTest::class.java)
    private lateinit var vertx: Vertx
    private lateinit var networkUtils: NetworkUtils
    private lateinit var protocolHandler: TPMSProtocolHandler
    private val testPort = 36750
    private val testHost = "localhost"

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
     * 测试基本客户端连接和心跳
     */
    @Test
    fun testClientConnection() = runBlocking {
        // 启动一个处理TPMS协议消息的服务器
        val serverLatch = CountDownLatch(1)
        var receivedCommandCode: Int? = null

        // 启动服务器
        networkUtils.startPassiveScan(testPort, testHost) { _, socket ->
            // 设置消息处理器
            socket.handler { buffer ->
                val data = buffer.bytes

                // 解析命令码
                receivedCommandCode = protocolHandler.parseCommandCode(data)
                logger.info("服务器收到命令: $receivedCommandCode")

                // 处理消息并发送响应
                val response = protocolHandler.processMessage(data)
                if (response != null) {
                    socket.write(Buffer.buffer(response))
                }
            }

            serverLatch.countDown()
        }

        // 等待服务器启动
        assertTrue(serverLatch.await(5, TimeUnit.SECONDS))

        // 创建并连接客户端
        val client = TPMSClient(vertx, testHost, testPort)
        val connected = client.connect()

        // 验证连接是否成功
        assertTrue(connected)

        // 发送心跳
        val response = client.sendHeartbeat()

        // 验证我们是否收到响应
        assertNotNull(response)

        // 解析响应命令码
        val responseCode = response?.let { protocolHandler.parseCommandCode(it) }

        // 验证服务器是否收到心跳命令
        assertEquals(TPMSConstants.CMD_HEARTBEAT, receivedCommandCode)

        // 验证响应是否具有正确的命令码
        assertNotNull(responseCode)
        assertEquals(TPMSConstants.CMD_HEARTBEAT_RE, responseCode)

        // 断开客户端连接
        client.disconnect()
    }

    /**
     * 测试查询版本信息
     */
    @Test
    fun testVersionQuery() = runBlocking {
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

            serverLatch.countDown()
        }

        // 等待服务器启动
        assertTrue(serverLatch.await(5, TimeUnit.SECONDS))

        // 创建并连接客户端
        val client = TPMSClient(vertx, testHost, testPort)
        client.connect()

        // 查询版本信息
        val response = client.queryVersion()

        // 验证我们是否收到响应
        assertNotNull(response)

        // 解析响应命令码
        val responseCode = response?.let { protocolHandler.parseCommandCode(it) }

        // 验证响应是否具有正确的命令码
        assertNotNull(responseCode)
        assertEquals(TPMSConstants.CMD_VERSION_RE, responseCode)

        // 断开客户端连接
        client.disconnect()
    }

    /**
     * 测试查询状态信息
     */
    @Test
    fun testStatusQuery() = runBlocking {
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

            serverLatch.countDown()
        }

        // 等待服务器启动
        assertTrue(serverLatch.await(5, TimeUnit.SECONDS))

        // 创建并连接客户端
        val client = TPMSClient(vertx, testHost, testPort)
        client.connect()

        // 查询状态信息
        val response = client.queryStatus()

        // 验证我们是否收到响应
        assertNotNull(response)

        // 解析响应命令码
        val responseCode = response?.let { protocolHandler.parseCommandCode(it) }

        // 验证响应是否具有正确的命令码
        assertNotNull(responseCode)
        assertEquals(TPMSConstants.CMD_GET_RELTIMESTATUS_RE, responseCode)

        // 断开客户端连接
        client.disconnect()
    }

    /**
     * 测试多个顺序命令
     */
    @Test
    fun testMultipleCommands() = runBlocking {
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

            serverLatch.countDown()
        }

        // 等待服务器启动
        assertTrue(serverLatch.await(5, TimeUnit.SECONDS))

        // 创建并连接客户端
        val client = TPMSClient(vertx, testHost, testPort)
        client.connect()

        // 发送多个命令
        val heartbeatResponse = client.sendHeartbeat()
        val versionResponse = client.queryVersion()
        val timeResponse = client.queryTime()
        val statusResponse = client.queryStatus()

        // 验证所有响应
        assertNotNull(heartbeatResponse)
        assertNotNull(versionResponse)
        assertNotNull(timeResponse)
        assertNotNull(statusResponse)

        // 解析响应命令码
        val heartbeatCode = heartbeatResponse?.let { protocolHandler.parseCommandCode(it) }
        val versionCode = versionResponse?.let { protocolHandler.parseCommandCode(it) }
        val timeCode = timeResponse?.let { protocolHandler.parseCommandCode(it) }
        val statusCode = statusResponse?.let { protocolHandler.parseCommandCode(it) }

        // 验证所有命令码
        assertEquals(TPMSConstants.CMD_HEARTBEAT_RE, heartbeatCode)
        assertEquals(TPMSConstants.CMD_VERSION_RE, versionCode)
        assertEquals(TPMSConstants.CMD_GET_DATE_RE, timeCode)
        assertEquals(TPMSConstants.CMD_GET_RELTIMESTATUS_RE, statusCode)

        // 断开客户端连接
        client.disconnect()
    }
}