package cn.iocoder.dfy.module.iot.test

import cn.iocoder.dfy.module.iot.test.utils.NetworkUtils
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.slf4j.LoggerFactory
import java.nio.charset.StandardCharsets
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * 客户端数据解析测试
 *
 * 该测试类启动一个TCP服务器，监听36750端口，等待客户端连接，
 * 接收客户端发送的二进制数据，并按照指定格式进行解析。
 *
 * @author lwc
 * @date 2023-07-05
 */
class ClientDataParsingTest {

    private val logger = LoggerFactory.getLogger(ClientDataParsingTest::class.java)
    private lateinit var vertx: Vertx
    private lateinit var networkUtils: NetworkUtils
    private var serverId: String? = null

    // 服务器配置
    private val SERVER_PORT = 36750

    // 用于保持测试运行
    private val latch = CountDownLatch(1)

    /**
     * 初始化测试环境
     */
    @Before
    fun setUp() {
        // 创建Vertx实例
        vertx = Vertx.vertx()

        // 创建NetworkUtils实例
        networkUtils = NetworkUtils(vertx)
    }

    /**
     * 清理资源
     */
    @After
    fun tearDown() {
        vertx.close()
    }

    /**
     * 测试解析客户端数据
     *
     * 启动TCP服务器监听36750端口，等待客户端连接，
     * 并解析接收到的二进制数据
     */
    @Test
    fun testParseClientData() {
        runBlocking {
            try {
                logger.info("正在启动服务器，端口: $SERVER_PORT")

                // 在36750端口启动被动扫描
                serverId = networkUtils.startPassiveScan(
                    port = SERVER_PORT,
                    host = "0.0.0.0"
                ) { deviceInfo, socket ->
                    // 当有新客户端连接时的回调
                    val clientIp = deviceInfo.ip
                    logger.info("客户端已连接: $clientIp:${deviceInfo.openPorts[0]}")

                    // 设置消息处理器
                    socket.handler { buffer ->
                        try {
                            // 获取原始字节数组
                            val data = buffer.bytes

                            // 将字节数组转换为十六进制字符串，便于日志记录
                            val hexString = bytesToHex(data)
                            logger.info("收到来自 $clientIp 的数据（长度：${data.size} 字节）")
                            logger.info("原始十六进制：$hexString")

                            // 解析二进制数据
                            val result = parseData(data)
                            logger.info("数据解析完成：\n$result")

                            // 发送响应确认
                            val response = createResponseMessage(data)
                            socket.write(Buffer.buffer(response))

                        } catch (e: Exception) {
                            logger.error("处理客户端消息时发生错误", e)
                        }
                    }

                    // 设置异常处理器
                    socket.exceptionHandler { e ->
                        logger.error("客户端连接异常: $clientIp", e)
                    }

                    // 设置关闭处理器
                    socket.closeHandler {
                        logger.info("客户端断开连接: $clientIp")
                    }
                }

                logger.info("服务器启动成功，监听端口: $SERVER_PORT")
                logger.info("等待客户端连接...")

                // 添加关闭钩子，确保程序退出时停止服务器
                Runtime.getRuntime().addShutdownHook(Thread {
                    logger.info("程序退出，关闭资源...")
                    latch.countDown()
                })

                // 等待，直到收到中断信号或超时
                latch.await(60, TimeUnit.MINUTES) // 最多运行60分钟

            } catch (e: Exception) {
                logger.error("客户端数据解析测试过程中发生错误", e)
            }
        }
    }

    /**
     * 解析二进制数据
     *
     * @param data 要解析的二进制数据
     * @return 解析结果字符串
     */
    private fun parseData(data: ByteArray): String {
        val sb = StringBuilder()

        try {
            // 检查数据长度
            sb.append("数据长度: ${data.size} 字节\n")

            // 如果是63字节的数据，按照指定格式解析
            if (data.size == 63) {
                // 1. 协议头（0-5字节）
                val header = bytesToHex(data.copyOfRange(0, 6))
                sb.append("协议头: $header\n")

                // 2. 客户端IP（6-9字节）：字节转IP地址
                val ipBytes = data.copyOfRange(6, 10)
                val clientIp = String.format("%d.%d.%d.%d",
                    ipBytes[0].toInt() and 0xFF,
                    ipBytes[1].toInt() and 0xFF,
                    ipBytes[2].toInt() and 0xFF,
                    ipBytes[3].toInt() and 0xFF)
                sb.append("客户端IP: $clientIp\n")

                // 3. 客户端MAC（10-15字节）：字节转MAC地址
                val macBytes = data.copyOfRange(10, 16)
                val clientMac = String.format("%02x:%02x:%02x:%02x:%02x:%02x",
                    macBytes[0].toInt() and 0xFF,
                    macBytes[1].toInt() and 0xFF,
                    macBytes[2].toInt() and 0xFF,
                    macBytes[3].toInt() and 0xFF,
                    macBytes[4].toInt() and 0xFF,
                    macBytes[5].toInt() and 0xFF)
                sb.append("客户端MAC: $clientMac\n")

                // 4. 设备ID（16-25字节）：ASCII字符串
                val deviceId = String(data.copyOfRange(16, 26), StandardCharsets.US_ASCII)
                sb.append("设备ID: $deviceId\n")

                // 5. 结尾标识（59-62字节）
                val tail = bytesToHex(data.copyOfRange(59, 63))
                sb.append("结尾标识: $tail")
            } else {
                // 如果不是63字节，则简单地显示前10个字节和后10个字节
                sb.append("前10个字节: ${bytesToHex(data.copyOfRange(0, Math.min(10, data.size)))}\n")
                if (data.size > 10) {
                    sb.append("后10个字节: ${bytesToHex(data.copyOfRange(Math.max(0, data.size - 10), data.size))}")
                }
            }
        } catch (e: Exception) {
            sb.append("解析错误: ${e.message}")
            logger.error("解析二进制数据时发生错误", e)
        }

        return sb.toString()
    }

    /**
     * 创建响应消息
     *
     * @param requestData 请求数据字节
     * @return 响应消息字节
     */
    private fun createResponseMessage(requestData: ByteArray): ByteArray {
        // 通过修改请求创建响应消息
        val responseBytes = ByteArray(requestData.size)
        System.arraycopy(requestData, 0, responseBytes, 0, requestData.size)

        // 修改消息类型（第3个字节）以表示响应
        if (responseBytes.size > 2) {
            responseBytes[2] = (responseBytes[2] + 1).toByte()
        }

        return responseBytes
    }

    /**
     * 辅助方法：字节数组转十六进制字符串
     *
     * @param bytes 字节数组
     * @return 十六进制字符串表示
     */
    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = "0123456789abcdef".toCharArray()
        val result = StringBuilder(bytes.size * 3)

        for (b in bytes) {
            val v = b.toInt() and 0xFF
            result.append(hexChars[v shr 4])
            result.append(hexChars[v and 0x0F])
            result.append(' ')
        }

        return result.toString().trim()
    }

    /**
     * 主方法，用于直接执行
     */
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            val test = ClientDataParsingTest()
            test.setUp()
            test.testParseClientData()
            // 不调用tearDown()，让服务器持续运行
        }
    }
}
