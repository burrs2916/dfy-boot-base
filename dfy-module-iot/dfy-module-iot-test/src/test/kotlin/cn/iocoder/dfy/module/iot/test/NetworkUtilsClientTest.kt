package cn.iocoder.dfy.module.iot.test

import cn.iocoder.dfy.module.iot.test.utils.ConnectionType
import cn.iocoder.dfy.module.iot.test.utils.DeviceInfo
import cn.iocoder.dfy.module.iot.test.utils.DeviceStatus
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
 * NetworkUtils客户端测试类
 *
 * 该类用于测试NetworkUtils的TCP服务器功能，启动一个监听36750端口的服务器，
 * 等待客户端连接并解析二进制数据。主要用于验证网络通信和数据解析功能。
 *
 * @author lwc
 * @date 2023-07-05
 */
class NetworkUtilsClientTest {

    /**
     * 日志记录器
     */
    private val logger = LoggerFactory.getLogger(NetworkUtilsClientTest::class.java)

    /**
     * Vert.x实例，用于创建异步网络服务
     */
    private lateinit var vertx: Vertx

    /**
     * 网络工具类实例，提供网络扫描和通信功能
     */
    private lateinit var networkUtils: NetworkUtils

    /**
     * 服务器ID，用于后续停止服务器
     */
    private var serverId: String? = null

    /**
     * 服务器监听端口
     */
    private val SERVER_PORT = 36750

    /**
     * 用于保持测试运行的锁
     */
    private val latch = CountDownLatch(1)

    /**
     * 测试前初始化环境
     *
     * 创建Vert.x实例和NetworkUtils实例，为测试做准备
     */
    @Before
    fun setUp() {
        // 创建Vertx实例
        vertx = Vertx.vertx()

        // 创建NetworkUtils实例
        networkUtils = NetworkUtils(vertx)
    }

    /**
     * 测试后清理资源
     *
     * 关闭Vert.x实例，释放资源
     */
    @After
    fun tearDown() {
        vertx.close()
    }

    /**
     * 测试TCP服务器功能
     *
     * 启动一个TCP服务器，监听指定端口，处理客户端连接和数据
     */
    @Test
    fun testTcpServer() {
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
                logger.error("TCP服务器测试过程中发生错误", e)
            }
        }
    }

    /**
     * 解析二进制数据
     *
     * 根据不同的数据长度和格式解析客户端发送的二进制数据。
     * 支持标准63字节格式和其他自定义格式的解析。
     *
     * @param data 要解析的二进制数据
     * @return 解析结果字符串，包含所有解析出的字段信息
     */
    private fun parseData(data: ByteArray): String {
        val sb = StringBuilder()

        try {
            // 检查数据长度
            sb.append("数据长度: ${data.size} 字节\n")

            // 如果是63字节的标准数据，按照指定格式解析
            if (data.size == 63) {
                // 1. 协议头（0-5字节）- 包含协议版本、消息类型等信息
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

                // 5. 设备类型（26-27字节）：2字节整数
                val deviceType = (data[26].toInt() and 0xFF) shl 8 or (data[27].toInt() and 0xFF)
                sb.append("设备类型: $deviceType\n")

                // 6. 固件版本（28-31字节）：4字节，格式为x.y.z.w
                val firmwareVersion = String.format("%d.%d.%d.%d",
                    data[28].toInt() and 0xFF,
                    data[29].toInt() and 0xFF,
                    data[30].toInt() and 0xFF,
                    data[31].toInt() and 0xFF)
                sb.append("固件版本: $firmwareVersion\n")

                // 7. 状态码（32-33字节）：2字节整数
                val statusCode = (data[32].toInt() and 0xFF) shl 8 or (data[33].toInt() and 0xFF)
                sb.append("状态码: $statusCode\n")

                // 8. 数据负载（34-58字节）：25字节，可能包含各种信息
                val payload = bytesToHex(data.copyOfRange(34, 59))
                sb.append("数据负载: $payload\n")

                // 9. 结尾标识（59-62字节）：4字节校验和或结束标记
                val tail = bytesToHex(data.copyOfRange(59, 63))
                sb.append("结尾标识: $tail")
            }
            // 如果是其他长度的数据，尝试通用解析
            else {
                // 显示完整的十六进制数据
                sb.append("完整十六进制数据: ${bytesToHex(data)}\n\n")

                // 尝试解析常见字段
                if (data.size >= 6) {
                    // 协议头（通常在开始的几个字节）
                    sb.append("可能的协议头: ${bytesToHex(data.copyOfRange(0, Math.min(6, data.size)))}\n")
                }

                // 尝试从数据中提取ASCII字符串
                val asciiParts = extractAsciiStrings(data)
                if (asciiParts.isNotEmpty()) {
                    sb.append("检测到的ASCII字符串:\n")
                    asciiParts.forEachIndexed { index, part ->
                        sb.append("  字符串${index + 1}: $part\n")
                    }
                }

                // 尝试提取可能的IP地址（4字节连续数据）
                if (data.size >= 4) {
                    for (i in 0..data.size - 4) {
                        val possibleIp = String.format("%d.%d.%d.%d",
                            data[i].toInt() and 0xFF,
                            data[i+1].toInt() and 0xFF,
                            data[i+2].toInt() and 0xFF,
                            data[i+3].toInt() and 0xFF)
                        // 简单验证是否可能是有效IP（每段不超过255）
                        if (possibleIp.matches(Regex("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}"))) {
                            sb.append("位置 $i 可能的IP地址: $possibleIp\n")
                        }
                    }
                }

                // 显示数据的不同解释方式
                if (data.size >= 2) {
                    // 尝试将前几个字节解释为长度字段
                    val possibleLength = (data[0].toInt() and 0xFF) shl 8 or (data[1].toInt() and 0xFF)
                    sb.append("前2字节作为长度解释: $possibleLength\n")
                }

                // 显示前16个字节和后16个字节的详细解析
                val frontSize = Math.min(16, data.size)
                sb.append("前${frontSize}个字节详细解析:\n")
                for (i in 0 until frontSize) {
                    val b = data[i].toInt() and 0xFF
                    sb.append(String.format("  字节%2d: 0x%02X (十进制: %3d, ASCII: %s)\n",
                        i, b, b, if (b >= 32 && b <= 126) "'" + b.toChar() + "'" else "不可打印"))
                }

                if (data.size > 16) {
                    val backStart = Math.max(16, data.size - 16)
                    sb.append("后${data.size - backStart}个字节详细解析:\n")
                    for (i in backStart until data.size) {
                        val b = data[i].toInt() and 0xFF
                        sb.append(String.format("  字节%2d: 0x%02X (十进制: %3d, ASCII: %s)\n",
                            i, b, b, if (b >= 32 && b <= 126) "'" + b.toChar() + "'" else "不可打印"))
                    }
                }
            }
        } catch (e: Exception) {
            sb.append("解析错误: ${e.message}")
            logger.error("解析二进制数据时发生错误", e)
        }

        return sb.toString()
    }

    /**
     * 从字节数组中提取可能的ASCII字符串
     *
     * 扫描字节数组，识别连续的可打印ASCII字符，并将其提取为字符串。
     * 用于从二进制数据中发现可能的文本信息。
     *
     * @param data 要分析的字节数组
     * @return 提取出的ASCII字符串列表
     */
    private fun extractAsciiStrings(data: ByteArray): List<String> {
        val result = mutableListOf<String>()
        val minLength = 3 // 最小有效ASCII字符串长度

        var currentString = StringBuilder()
        var consecutiveAscii = 0

        for (i in data.indices) {
            val b = data[i].toInt() and 0xFF
            // 检查是否是可打印ASCII字符
            if (b in 32..126) {
                currentString.append(b.toChar())
                consecutiveAscii++
            } else {
                // 如果遇到非ASCII字符且已累积足够长度的字符串
                if (consecutiveAscii >= minLength) {
                    result.add(currentString.toString())
                }
                currentString = StringBuilder()
                consecutiveAscii = 0
            }
        }

        // 检查最后一个字符串
        if (consecutiveAscii >= minLength) {
            result.add(currentString.toString())
        }

        return result
    }

    /**
     * 创建响应消息
     *
     * 根据接收到的请求数据创建相应的响应消息。
     * 通常是复制原始请求并修改某些字段（如消息类型）来表示这是一个响应。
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
     * 字节数组转十六进制字符串
     *
     * 将二进制字节数组转换为可读的十六进制字符串表示，
     * 每个字节转换为两个十六进制字符，字节之间用空格分隔。
     *
     * @param bytes 要转换的字节数组
     * @return 格式化的十六进制字符串表示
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
     * 主方法，用于直接执行测试
     *
     * 可以通过直接运行此方法启动TCP服务器，而不是通过JUnit测试框架
     */
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            val test = NetworkUtilsClientTest()
            test.setUp()
            test.testTcpServer()
            // 不调用tearDown()，让服务器持续运行
        }
    }
}