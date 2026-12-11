package cn.iocoder.dfy.module.iot.test

import cn.iocoder.dfy.module.iot.test.utils.NetworkUtils
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.slf4j.LoggerFactory
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.xml.bind.DatatypeConverter

/**
 * 二进制协议测试类
 *
 * 启动TCP服务器监听36750端口，接收并解析二进制消息
 *
 * @author lwc
 * @date 2023-07-05
 */
class BinaryProtocolTest {

    private val logger = LoggerFactory.getLogger(BinaryProtocolTest::class.java)
    private lateinit var vertx: Vertx
    private lateinit var networkUtils: NetworkUtils
    private var serverId: String? = null

    /**
     * 测试前初始化
     */
    @Before
    fun setUp() {
        // 创建Vertx实例
        vertx = Vertx.vertx()

        // 创建NetworkUtils实例
        networkUtils = NetworkUtils(vertx)
    }

    /**
     * 测试后清理
     */
    @After
    fun tearDown() {
        vertx.close()
    }

    /**
     * 测试二进制协议解析
     *
     * 启动TCP服务器监听36750端口，接收并解析二进制消息
     */
    @Test
    fun testBinaryProtocol() {
        runBlocking {
            try {
                logger.info("开始测试二进制协议解析")

                // 启动被动扫描，监听36750端口
                serverId = networkUtils.startPassiveScan(
                    port = 36750,
                    host = "0.0.0.0"
                ) { deviceInfo, socket ->
                    // 当有新客户端连接时的回调
                    logger.info("检测到新客户端连接: ${deviceInfo.ip}:${deviceInfo.openPorts[0]}")

                    // 设置消息处理器
                    socket.handler { buffer ->
                        // 获取原始字节数组
                        val bytes = buffer.bytes

                        // 将字节数组转换为十六进制字符串，便于日志记录
                        val hexString = DatatypeConverter.printHexBinary(bytes)
                        logger.info("收到二进制消息，长度: ${bytes.size} 字节, 十六进制: $hexString")

                        // 解析二进制消息
                        val parsedMessage = parseBinaryMessage(bytes)
                        logger.info("解析结果: $parsedMessage")

                        // 发送响应确认
                        val response = createResponseMessage(bytes)
                        socket.write(Buffer.buffer(response))
                    }
                }

                logger.info("二进制协议服务器启动成功，监听端口: 36750")
                logger.info("等待客户端连接...")

                // 使用CountDownLatch保持测试运行
                val latch = CountDownLatch(1)

                // 添加关闭钩子，确保程序退出时停止服务器
                Runtime.getRuntime().addShutdownHook(Thread {
                    logger.info("程序退出，关闭资源...")
                    latch.countDown()
                })

                // 等待，直到收到中断信号或超时
                latch.await(10, TimeUnit.MINUTES) // 最多运行10分钟

            } catch (e: Exception) {
                logger.error("测试二进制协议时发生错误", e)
            }
        }
    }

    /**
     * 解析二进制消息
     *
     * 根据示例数据 "ffff01010212c0a80a4b00149752558131323334353637383935000000000000000000000000000000000000000000000000000000000000000000020127fa"
     * 进行解析
     *
     * @param bytes 二进制消息字节数组
     * @return 解析后的消息对象
     */
    private fun parseBinaryMessage(bytes: ByteArray): BinaryMessage {
        try {
            // 创建消息对象
            val message = BinaryMessage()

            // 检查消息长度
            if (bytes.size < 10) {
                throw IllegalArgumentException("消息长度不足，无法解析")
            }

            // 解析消息头
            message.header = (bytes[0].toInt() and 0xFF shl 8) or (bytes[1].toInt() and 0xFF)

            // 解析消息类型
            message.messageType = bytes[2].toInt() and 0xFF

            // 解析消息子类型
            message.subType = bytes[3].toInt() and 0xFF

            // 解析消息长度
            message.length = bytes[4].toInt() and 0xFF

            // 解析IP地址 (假设IP地址从第5个字节开始，占4个字节)
            if (bytes.size >= 9) {
                message.ipAddress = "${bytes[5].toInt() and 0xFF}.${bytes[6].toInt() and 0xFF}.${bytes[7].toInt() and 0xFF}.${bytes[8].toInt() and 0xFF}"
            }

            // 解析端口号 (假设端口号从第9个字节开始，占2个字节)
            if (bytes.size >= 11) {
                message.port = (bytes[9].toInt() and 0xFF shl 8) or (bytes[10].toInt() and 0xFF)
            }

            // 解析设备ID (假设设备ID从第11个字节开始)
            if (bytes.size >= 21) {
                val deviceIdBytes = ByteArray(10)
                System.arraycopy(bytes, 11, deviceIdBytes, 0, 10)
                message.deviceId = String(deviceIdBytes).trim { it <= ' ' }
            }

            // 解析校验和 (假设校验和是最后2个字节)
            if (bytes.size >= 2) {
                message.checksum = (bytes[bytes.size - 2].toInt() and 0xFF shl 8) or (bytes[bytes.size - 1].toInt() and 0xFF)
            }

            // 计算实际校验和
            var calculatedChecksum = 0
            for (i in 0 until bytes.size - 2) {
                calculatedChecksum += bytes[i].toInt() and 0xFF
            }
            calculatedChecksum = calculatedChecksum and 0xFFFF

            // 验证校验和
            message.checksumValid = (message.checksum == calculatedChecksum)

            return message
        } catch (e: Exception) {
            logger.error("解析二进制消息失败", e)
            return BinaryMessage(error = "解析失败: ${e.message}")
        }
    }

    /**
     * 创建响应消息
     *
     * @param requestBytes 请求消息字节数组
     * @return 响应消息字节数组
     */
    private fun createResponseMessage(requestBytes: ByteArray): ByteArray {
        // 创建响应消息，这里简单地将请求消息的类型字节+1作为响应
        val responseBytes = ByteArray(requestBytes.size)
        System.arraycopy(requestBytes, 0, responseBytes, 0, requestBytes.size)

        // 修改消息类型（第3个字节）为响应类型
        if (responseBytes.size > 2) {
            responseBytes[2] = (responseBytes[2] + 1).toByte()
        }

        // 重新计算校验和
        var checksum = 0
        for (i in 0 until responseBytes.size - 2) {
            checksum += responseBytes[i].toInt() and 0xFF
        }
        checksum = checksum and 0xFFFF

        // 设置校验和（最后两个字节）
        if (responseBytes.size >= 2) {
            responseBytes[responseBytes.size - 2] = (checksum shr 8).toByte()
            responseBytes[responseBytes.size - 1] = (checksum and 0xFF).toByte()
        }

        return responseBytes
    }

    /**
     * 二进制消息数据类
     */
    data class BinaryMessage(
        var header: Int = 0,
        var messageType: Int = 0,
        var subType: Int = 0,
        var length: Int = 0,
        var ipAddress: String = "",
        var port: Int = 0,
        var deviceId: String = "",
        var checksum: Int = 0,
        var checksumValid: Boolean = false,
        var error: String = ""
    ) {
        override fun toString(): String {
            if (error.isNotEmpty()) {
                return "错误: $error"
            }

            return """
                消息头: 0x${header.toString(16)}
                消息类型: $messageType
                消息子类型: $subType
                消息长度: $length
                IP地址: $ipAddress
                端口: $port
                设备ID: $deviceId
                校验和: 0x${checksum.toString(16)} (${if (checksumValid) "有效" else "无效"})
            """.trimIndent()
        }
    }

    /**
     * 主方法，可以直接运行
     */
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            val test = BinaryProtocolTest()
            test.setUp()
            test.testBinaryProtocol()
            // 不调用tearDown()，让服务器持续运行
        }
    }
}