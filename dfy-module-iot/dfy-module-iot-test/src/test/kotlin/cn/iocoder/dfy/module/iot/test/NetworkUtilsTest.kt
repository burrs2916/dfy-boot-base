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

/**
 * NetworkUtils工具类测试
 *
 * 测试被动扫描功能，启动TCP服务器监听36750端口，
 * 监测客户端连接并打印接收的消息
 *
 * @author lwc
 * @date 2023-07-05
 */
class NetworkUtilsTest {

    private val logger = LoggerFactory.getLogger(NetworkUtilsTest::class.java)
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
     * 测试被动扫描功能
     *
     * 启动TCP服务器监听36750端口，等待客户端连接
     */
    @Test
    fun testPassiveScan() {
        runBlocking {
            try {
                logger.info("开始测试被动扫描功能")

                // 启动被动扫描，监听36750端口
                serverId = networkUtils.startPassiveScan(
                    port = 36750,
                    host = "0.0.0.0"
                ) { deviceInfo, socket ->
                    // 当有新客户端连接时的回调
                    logger.info("检测到新客户端连接: ${deviceInfo.ip}:${deviceInfo.openPorts[0]}")

                    // 设置消息处理器
                    socket.handler { buffer ->
                        val message = buffer.toString()
                        logger.info("收到客户端消息: $message")

                        // 发送响应
                        socket.write(Buffer.buffer("服务器已收到您的消息: $message"))
                    }
                }

                logger.info("被动扫描服务器启动成功，监听端口: 36750")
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
                logger.error("测试被动扫描时发生错误", e)
            }
        }
    }

    /**
     * 主方法，可以直接运行
     */
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            val test = NetworkUtilsTest()
            test.setUp()
            test.testPassiveScan()
            // 不调用tearDown()，让服务器持续运行
        }
    }
}