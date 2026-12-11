package cn.iocoder.dfy.module.iot.test.service

import cn.iocoder.dfy.module.iot.test.config.IotTestProperties
import cn.iocoder.dfy.module.iot.test.processor.MessageListener
import cn.iocoder.dfy.module.iot.test.processor.MessageProcessor
import cn.iocoder.dfy.module.iot.test.processor.MessageProcessorConfig
import cn.iocoder.dfy.module.iot.test.server.ConnectionHandler
import cn.iocoder.dfy.module.iot.test.server.TcpServer
import cn.iocoder.dfy.module.iot.test.server.TcpServerConfig
import cn.iocoder.dfy.module.iot.test.utils.DeviceInfo
import cn.iocoder.dfy.module.iot.test.utils.NetworkUtils
import io.vertx.core.Vertx
import io.vertx.core.net.NetSocket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import javax.annotation.PostConstruct
import javax.annotation.PreDestroy

/**
 * IoT测试服务实现类
 * 
 * 提供网络扫描、设备发现和TCP服务器功能
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Service
class IotTestService(
    private val vertx: Vertx,
    private val properties: IotTestProperties,
    private val tcpServerConfig: TcpServerConfig,
    private val messageProcessorConfig: MessageProcessorConfig
) {
    private val logger = LoggerFactory.getLogger(IotTestService::class.java)
    
    private val networkUtils = NetworkUtils(vertx)
    private val tcpServer = TcpServer(vertx, tcpServerConfig)
    private val messageProcessor = MessageProcessor(messageProcessorConfig)
    
    private val deviceListeners = mutableListOf<DeviceDiscoveryListener>()
    private val coroutineScope = CoroutineScope(Dispatchers.IO)
    
    /**
     * 初始化服务
     */
    @PostConstruct
    fun init() {
        // 添加消息处理器
        tcpServer.addMessageHandler(messageProcessor)
        
        // 添加连接处理器
        tcpServer.addConnectionHandler(object : ConnectionHandler {
            override fun onConnect(clientId: String, socket: NetSocket) {
                logger.info("客户端连接: $clientId")
            }
            
            override fun onDisconnect(clientId: String) {
                logger.info("客户端断开连接: $clientId")
            }
        })
        
        logger.info("IoT测试服务初始化完成")
    }
    
    /**
     * 销毁服务
     */
    @PreDestroy
    suspend fun destroy() {
        tcpServer.stop()
        logger.info("IoT测试服务已停止")
    }
    
    /**
     * 启动TCP服务器
     * 
     * @return 启动成功返回true，否则返回false
     */
    suspend fun startTcpServer(): Boolean {
        return tcpServer.start()
    }
    
    /**
     * 停止TCP服务器
     */
    suspend fun stopTcpServer() {
        tcpServer.stop()
    }
    
    /**
     * 主动扫描网络设备
     * 
     * @param cidr CIDR格式的网段表示，如"192.168.1.0/24"
     * @param ports 要扫描的端口列表
     * @param timeout 连接超时时间(毫秒)
     * @param threads 扫描线程数
     */
    suspend fun scanNetwork(
        cidr: String = properties.network.scan.cidr,
        portsStr: String = properties.network.scan.ports,
        timeout: Int = properties.network.scan.timeout,
        threads: Int = properties.network.scan.threads
    ) {
        // 解析端口列表
        val ports = portsStr.split(",").mapNotNull { it.trim().toIntOrNull() }
        
        logger.info("开始扫描网段: $cidr, 端口: $ports")
        
        // 清除之前的扫描结果
        networkUtils.clearDiscoveredDevices()
        
        // 开始扫描
        networkUtils.scanNetwork(cidr, ports, timeout, threads) { deviceInfo ->
            // 通知所有设备发现监听器
            deviceListeners.forEach { listener ->
                try {
                    listener.onDeviceDiscovered(deviceInfo)
                } catch (e: Exception) {
                    logger.error("执行设备发现监听器时发生错误", e)
                }
            }
        }
    }
    
    /**
     * 启动被动扫描模式
     * 
     * @param port 监听的端口
     * @param host 监听的主机地址
     * @return 服务器ID
     */
    suspend fun startPassiveScan(
        port: Int = tcpServerConfig.port,
        host: String = tcpServerConfig.host
    ): String {
        logger.info("启动被动扫描模式，监听: $host:$port")
        
        return networkUtils.startPassiveScan(port, host) { deviceInfo, socket ->
            // 通知所有设备发现监听器
            deviceListeners.forEach { listener ->
                try {
                    listener.onDeviceDiscovered(deviceInfo)
                } catch (e: Exception) {
                    logger.error("执行设备发现监听器时发生错误", e)
                }
            }
        }
    }
    
    /**
     * 测试设备连接
     * 
     * @param ip 设备IP地址
     * @param port 设备端口
     * @param message 测试消息
     * @param timeout 超时时间(毫秒)
     * @return 设备响应
     */
    suspend fun testDeviceConnection(
        ip: String,
        port: Int,
        message: String,
        timeout: Int = properties.network.scan.timeout
    ): String {
        return networkUtils.testDeviceConnection(ip, port, message, timeout)
    }
    
    /**
     * 向客户端发送消息
     * 
     * @param clientId 客户端ID
     * @param message 消息对象
     * @return 发送成功返回true，否则返回false
     */
    fun sendMessage(clientId: String, message: Any): Boolean {
        // 编码消息
        val encodedMessage = messageProcessor.encodeMessage(message)
        
        // 发送消息
        return tcpServer.sendMessage(clientId, encodedMessage)
    }
    
    /**
     * 向客户端发送二进制消息
     * 
     * @param clientId 客户端ID
     * @param message 消息对象
     * @return 发送成功返回true，否则返回false
     */
    fun sendBinaryMessage(clientId: String, message: Any): Boolean {
        // 编码消息为二进制
        val buffer = messageProcessor.encodeMessageToBuffer(message)
        
        // 发送二进制消息
        return tcpServer.sendBuffer(clientId, buffer)
    }
    
    /**
     * 广播消息给所有客户端
     * 
     * @param message 消息对象
     * @return 成功发送的客户端数量
     */
    fun broadcastMessage(message: Any): Int {
        // 编码消息
        val encodedMessage = messageProcessor.encodeMessage(message)
        
        // 广播消息
        return tcpServer.broadcastMessage(encodedMessage)
    }
    
    /**
     * 获取已发现的所有设备
     * 
     * @return 设备信息列表
     */
    fun getDiscoveredDevices(): List<DeviceInfo> {
        return networkUtils.getDiscoveredDevices()
    }
    
    /**
     * 获取当前连接的客户端数量
     * 
     * @return 客户端数量
     */
    fun getClientCount(): Int {
        return tcpServer.getClientCount()
    }
    
    /**
     * 获取所有连接的客户端ID
     * 
     * @return 客户端ID列表
     */
    fun getClientIds(): List<String> {
        return tcpServer.getClientIds()
    }
    
    /**
     * 添加设备发现监听器
     * 
     * @param listener 设备发现监听器
     */
    fun addDeviceDiscoveryListener(listener: DeviceDiscoveryListener) {
        deviceListeners.add(listener)
    }
    
    /**
     * 移除设备发现监听器
     * 
     * @param listener 设备发现监听器
     * @return 移除成功返回true，否则返回false
     */
    fun removeDeviceDiscoveryListener(listener: DeviceDiscoveryListener): Boolean {
        return deviceListeners.remove(listener)
    }
    
    /**
     * 添加消息监听器
     * 
     * @param listener 消息监听器
     */
    fun addMessageListener(listener: MessageListener) {
        messageProcessor.addMessageListener(listener)
    }
    
    /**
     * 移除消息监听器
     * 
     * @param listener 消息监听器
     * @return 移除成功返回true，否则返回false
     */
    fun removeMessageListener(listener: MessageListener): Boolean {
        return messageProcessor.removeMessageListener(listener)
    }
    
    /**
     * 启动扫描任务
     * 
     * @param cidr CIDR格式的网段表示
     * @param portsStr 端口列表字符串
     */
    fun startScanTask(cidr: String, portsStr: String) {
        coroutineScope.launch {
            try {
                scanNetwork(cidr, portsStr)
            } catch (e: Exception) {
                logger.error("执行扫描任务时发生错误", e)
            }
        }
    }
}

/**
 * 设备发现监听器接口
 */
interface DeviceDiscoveryListener {
    /**
     * 处理发现的设备
     * 
     * @param deviceInfo 设备信息
     */
    fun onDeviceDiscovered(deviceInfo: DeviceInfo)
}
