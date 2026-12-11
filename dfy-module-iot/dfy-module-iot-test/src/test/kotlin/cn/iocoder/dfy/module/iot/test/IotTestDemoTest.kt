package cn.iocoder.dfy.module.iot.test

import cn.iocoder.dfy.module.iot.test.processor.DataFormat
import cn.iocoder.dfy.module.iot.test.processor.MessageListener
import cn.iocoder.dfy.module.iot.test.processor.MessageProcessorConfig
import cn.iocoder.dfy.module.iot.test.server.MessageFormat
import cn.iocoder.dfy.module.iot.test.server.TcpServer
import cn.iocoder.dfy.module.iot.test.server.TcpServerConfig
import cn.iocoder.dfy.module.iot.test.service.DeviceDiscoveryListener
import cn.iocoder.dfy.module.iot.test.service.IotTestService
import cn.iocoder.dfy.module.iot.test.utils.DeviceInfo
import cn.iocoder.dfy.module.iot.test.utils.IotTestUtil
import cn.iocoder.dfy.module.iot.test.utils.NetworkUtils
import io.vertx.core.Vertx
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.slf4j.LoggerFactory
import java.nio.ByteOrder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * IoT测试模块演示测试类
 * 
 * 演示如何使用IoT测试模块的各种功能
 * 
 * @author lwc
 * @date 2023-07-05
 */
class IotTestDemoTest {
    private val logger = LoggerFactory.getLogger(IotTestDemoTest::class.java)
    
    private lateinit var vertx: Vertx
    private lateinit var networkUtils: NetworkUtils
    
    @Before
    fun setUp() {
        vertx = Vertx.vertx()
        networkUtils = NetworkUtils(vertx)
    }
    
    @After
    fun tearDown() {
        vertx.close()
    }
    
    /**
     * 测试CIDR解析功能，小子网
     */
    @Test
    fun testCIDRBigParsing() {
        val cidr = "192.168.10.0/30"
        val ipAddresses = networkUtils.parseCIDR(cidr)
        
        logger.info("CIDR $cidr 解析结果:")
        ipAddresses.forEach { ip ->
            logger.info("- $ip")
        }
        
        assert(ipAddresses.size == 4) // 192.168.10.0, 192.168.10.1, 192.168.10.2, 192.168.10.3
    }

    /**
     * 测试CIDR解析功能，小子网
     */
    @Test
    fun testCIDRSmallParsing() {
        val cidr = "192.168.10.0/24"
        val ipAddresses = networkUtils.parseCIDR(cidr)

        logger.info("CIDR $cidr 解析结果:")
        ipAddresses.forEach { ip ->
            logger.info("- $ip")
        }

        assert(ipAddresses.size == 256) // 192.168.10.0至192.168.10.255
    }


    /**
     * 测试TCP服务器功能
     */
    @Test
    fun testTcpServer() = runBlocking {
        // 创建TCP服务器配置
        val serverConfig = TcpServerConfig(
            port = 36750,
            host = "0.0.0.0",
            messageFormat = MessageFormat.LENGTH_FIELD,
            lengthFieldLength = 4,
            byteOrder = ByteOrder.BIG_ENDIAN
        )
        
        // 创建消息处理器配置
        val processorConfig = MessageProcessorConfig(
            dataFormat = DataFormat.JSON,
            charset = "UTF-8"
        )
        
        // 创建TCP服务器
        val server = TcpServer(vertx, serverConfig)
        
        // 启动服务器
        val started = server.start()
        assert(started)
        
        // 等待服务器启动完成
        Thread.sleep(1000)
        
        // 创建客户端并发送消息
//        val response = IotTestUtil.testTcpClient(
//            host = "localhost",
//            port = 9000,
//            message = """{"command":"test","data":"Hello, World!"}""",
//            messageFormat = MessageFormat.LENGTH_FIELD
//        )
        
//        logger.info("服务器响应: $response")
        
        // 停止服务器
        server.stop()
    }
    
    /**
     * 测试网络扫描功能
     */
    @Test
    fun testNetworkScan() = runBlocking {
        // 使用本地回环地址进行测试
//        val cidr = "127.0.0.1/32"
        val cidr = "192.168.10.0/24"
        val ports = listOf(22, 80, 443, 8080, 9000)
        
        // 启动一个测试服务器在36750端口
        val serverConfig = TcpServerConfig(
            port = 36750,
            host = "0.0.0.0"
        )
        val server = TcpServer(vertx, serverConfig)
        server.start()
        
        // 等待服务器启动完成
        Thread.sleep(1000)
        
        // 执行网络扫描
        val latch = CountDownLatch(1)
        var discoveredDevices = 0
        
        networkUtils.scanNetwork(cidr, ports, 1000, 5) { deviceInfo ->
            logger.info("发现设备: ${deviceInfo.ip}, 开放端口: ${deviceInfo.openPorts}")
            discoveredDevices++
            latch.countDown()
        }
        
        // 等待扫描完成
        latch.await(10, TimeUnit.SECONDS)
        
        // 停止服务器
        server.stop()
        
        // 验证结果
        assert(discoveredDevices > 0)
    }
    
    /**
     * 测试IoT测试服务
     */
    @Test
    fun testIotTestService() = runBlocking {
        // 创建配置
        val serverConfig = TcpServerConfig(
            port = 36750,
            host = "0.0.0.0"
        )
        val processorConfig = MessageProcessorConfig(
            dataFormat = DataFormat.JSON
        )
        
        // 创建测试属性对象
        val properties = cn.iocoder.dfy.module.iot.test.config.IotTestProperties()
        
        // 创建服务
        val service = IotTestService(vertx, properties, serverConfig, processorConfig)
        
        // 添加设备发现监听器
        service.addDeviceDiscoveryListener(object : DeviceDiscoveryListener {
            override fun onDeviceDiscovered(deviceInfo: DeviceInfo) {
                logger.info("服务发现设备: ${deviceInfo.ip}, 开放端口: ${deviceInfo.openPorts}")
            }
        })
        
        // 添加消息监听器
        service.addMessageListener(object : MessageListener {
            override fun onMessageReceived(clientId: String, message: Any) {
                logger.info("收到客户端消息: $clientId, 内容: $message")
                
                // 发送响应
                service.sendMessage(clientId, mapOf("status" to "ok", "message" to "Hello, Client!"))
            }
        })
        
        // 初始化服务
        service.init()
        
        // 启动TCP服务器
        val started = service.startTcpServer()
        assert(started)
        
        // 等待服务器启动完成
        Thread.sleep(1000)
        
        // 创建客户端并发送消息
//        val response = IotTestUtil.testTcpClient(
//            host = "localhost",
//            port = 9000,
//            message = """{"command":"test","data":"Hello, Server!"}"""
//        )
//
//        logger.info("服务器响应: $response")
        
        // 执行网络扫描
        service.scanNetwork("192.168.10.0/24", "36750")
        
        // 等待扫描完成
        Thread.sleep(2000)
        
        // 获取发现的设备
        val devices = service.getDiscoveredDevices()
        logger.info("发现设备数量: ${devices.size}")
        
        // 停止服务
        service.stopTcpServer()
    }
}