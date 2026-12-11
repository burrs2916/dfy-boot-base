package cn.iocoder.dfy.module.iot.spray.service

import cn.iocoder.dfy.module.iot.spray.client.SprayClient
import cn.iocoder.dfy.module.iot.spray.model.DeviceInfo
import cn.iocoder.dfy.module.iot.spray.protocol.generic.LoggingDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolEncoder
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayConstants
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayProtocolHandler
import cn.iocoder.dfy.module.iot.spray.repository.DeviceRepository
import cn.iocoder.dfy.module.iot.spray.server.TcpServer
import cn.iocoder.dfy.module.iot.spray.utils.DeviceStatus
import cn.iocoder.dfy.module.iot.spray.utils.NetworkUtils
import io.vertx.core.Vertx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.util.*
import javax.annotation.PostConstruct
import javax.annotation.PreDestroy

/**
 * 喷雾服务
 * 
 * 提供喷雾设备的管理和控制功能
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Service
class SprayService(
    private val vertx: Vertx,
    private val tcpServer: TcpServer,
    private val networkUtils: NetworkUtils,
    private val deviceRepository: DeviceRepository,
    private val protocolDecoder: ProtocolDecoder,
    private val protocolEncoder: ProtocolEncoder,
    private val sprayProtocolHandler: SprayProtocolHandler,
    private val loggingDecoder: LoggingDecoder
) {
    private val logger = LoggerFactory.getLogger(SprayService::class.java)
    private val scope = CoroutineScope(Dispatchers.IO)
    
    /**
     * 初始化服务
     */
    @PostConstruct
    fun init() {
        // 启动TCP服务器
        scope.launch {
            try {
                val started = tcpServer.start()
                if (started) {
                    logger.info("TCP服务器启动成功")
                } else {
                    logger.error("TCP服务器启动失败")
                }
            } catch (e: Exception) {
                logger.error("TCP服务器启动异常", e)
            }
        }
    }
    
    /**
     * 销毁服务
     */
    @PreDestroy
    fun destroy() {
        // 停止TCP服务器
        scope.launch {
            try {
                val stopped = tcpServer.stop()
                if (stopped) {
                    logger.info("TCP服务器停止成功")
                } else {
                    logger.error("TCP服务器停止失败")
                }
            } catch (e: Exception) {
                logger.error("TCP服务器停止异常", e)
            }
        }
    }
    
    /**
     * 扫描网络设备
     * 
     * @param cidr CIDR格式的网段表示，如"192.168.1.0/24"
     * @param ports 要扫描的端口列表
     * @param timeout 连接超时时间(毫秒)
     * @param threads 扫描线程数
     * @return 发现的设备数量
     */
    suspend fun scanDevices(
        cidr: String,
        ports: List<Int>,
        timeout: Int = 5000,
        threads: Int = 10
    ): Int {
        var discoveredCount = 0
        
        networkUtils.scanNetwork(cidr, ports, timeout, threads) { deviceInfo ->
            // 保存设备信息
            val device = DeviceInfo().apply {
                ip = deviceInfo.ip
                status = when (deviceInfo.status) {
                    DeviceStatus.ONLINE -> SprayConstants.STATUS_ONLINE
                    DeviceStatus.OFFLINE -> SprayConstants.STATUS_OFFLINE
                    else -> SprayConstants.ERROR_UNKNOWN
                }
                lastCommunicationTime = LocalDateTime.now()
            }
            
            // 保存到数据库
            deviceRepository.save(device)
            discoveredCount++
        }
        
        return discoveredCount
    }
    
    /**
     * 获取所有设备
     * 
     * @return 设备列表
     */
    fun getAllDevices(): List<DeviceInfo> {
        return deviceRepository.findAll()
    }
    
    /**
     * 获取在线设备
     * 
     * @return 在线设备列表
     */
    fun getOnlineDevices(): List<DeviceInfo> {
        return deviceRepository.findByStatus(SprayConstants.STATUS_ONLINE)
    }
    
    /**
     * 获取喷雾中的设备
     * 
     * @return 喷雾中的设备列表
     */
    fun getSprayingDevices(): List<DeviceInfo> {
        return deviceRepository.findByStatus(SprayConstants.STATUS_SPRAYING)
    }
    
    /**
     * 获取设备详情
     * 
     * @param id 设备ID
     * @return 设备信息，如果未找到则返回null
     */
    fun getDeviceById(id: Long): DeviceInfo? {
        return deviceRepository.findById(id).orElse(null)
    }
    
    /**
     * 更新设备状态
     * 
     * @param id 设备ID
     * @param status 设备状态
     * @return 是否更新成功
     */
    fun updateDeviceStatus(id: Long, status: Int): Boolean {
        val device = deviceRepository.findById(id).orElse(null) ?: return false
        
        device.status = status
        device.updateTime = LocalDateTime.now()
        deviceRepository.save(device)
        
        return true
    }
    
    /**
     * 启动设备喷雾
     * 
     * @param id 设备ID
     * @return 是否成功
     */
    suspend fun startSpray(id: Long): Boolean {
        val device = deviceRepository.findById(id).orElse(null) ?: return false
        
        // 创建客户端
        val client = createClient()
        
        try {
            // 连接设备
            val connected = client.connect(device.ip!!, 9876)
            if (!connected) {
                return false
            }
            
            // 发送启动喷雾命令
            val response = client.startSpray()
            
            // 检查响应
            if (response == null || response.size < 2) {
                return false
            }
            
            // 解析响应命令码
            val responseCode = ((response[0].toInt() and 0xFF) shl 8) or (response[1].toInt() and 0xFF)
            
            // 检查响应命令码
            if (responseCode != SprayConstants.CMD_START_SPRAY_RE) {
                return false
            }
            
            // 更新设备状态
            device.status = SprayConstants.STATUS_SPRAYING
            device.updateTime = LocalDateTime.now()
            device.lastCommunicationTime = LocalDateTime.now()
            deviceRepository.save(device)
            
            return true
        } catch (e: Exception) {
            logger.error("启动喷雾失败: ${device.ip}", e)
            return false
        } finally {
            client.disconnect()
        }
    }
    
    /**
     * 停止设备喷雾
     * 
     * @param id 设备ID
     * @return 是否成功
     */
    suspend fun stopSpray(id: Long): Boolean {
        val device = deviceRepository.findById(id).orElse(null) ?: return false
        
        // 创建客户端
        val client = createClient()
        
        try {
            // 连接设备
            val connected = client.connect(device.ip!!, 9876)
            if (!connected) {
                return false
            }
            
            // 发送停止喷雾命令
            val response = client.stopSpray()
            
            // 检查响应
            if (response == null || response.size < 2) {
                return false
            }
            
            // 解析响应命令码
            val responseCode = ((response[0].toInt() and 0xFF) shl 8) or (response[1].toInt() and 0xFF)
            
            // 检查响应命令码
            if (responseCode != SprayConstants.CMD_STOP_SPRAY_RE) {
                return false
            }
            
            // 更新设备状态
            device.status = SprayConstants.STATUS_ONLINE
            device.updateTime = LocalDateTime.now()
            device.lastCommunicationTime = LocalDateTime.now()
            deviceRepository.save(device)
            
            return true
        } catch (e: Exception) {
            logger.error("停止喷雾失败: ${device.ip}", e)
            return false
        } finally {
            client.disconnect()
        }
    }
    
    /**
     * 设置喷雾参数
     * 
     * @param id 设备ID
     * @param intensity 喷雾强度(0-100)
     * @param interval 喷雾间隔(秒)
     * @param duration 喷雾持续时间(秒)
     * @param temperatureThreshold 温度阈值(摄氏度)
     * @param humidityThreshold 湿度阈值(%)
     * @param autoMode 是否自动模式
     * @return 是否成功
     */
    suspend fun setSprayParams(
        id: Long,
        intensity: Int,
        interval: Int,
        duration: Int,
        temperatureThreshold: Float,
        humidityThreshold: Int,
        autoMode: Boolean
    ): Boolean {
        val device = deviceRepository.findById(id).orElse(null) ?: return false
        
        // 创建客户端
        val client = createClient()
        
        try {
            // 连接设备
            val connected = client.connect(device.ip!!, 9876)
            if (!connected) {
                return false
            }
            
            // 发送设置参数命令
            val response = client.setSprayParams(
                intensity = intensity,
                interval = interval,
                duration = duration,
                temperatureThreshold = temperatureThreshold,
                humidityThreshold = humidityThreshold,
                autoMode = autoMode
            )
            
            // 检查响应
            if (response == null || response.size < 2) {
                return false
            }
            
            // 解析响应命令码
            val responseCode = ((response[0].toInt() and 0xFF) shl 8) or (response[1].toInt() and 0xFF)
            
            // 检查响应命令码
            if (responseCode != SprayConstants.CMD_SET_SPRAY_PARAMS_RE) {
                return false
            }
            
            // 更新设备参数
            device.sprayIntensity = intensity
            device.sprayInterval = interval
            device.sprayDuration = duration
            device.temperatureThreshold = temperatureThreshold
            device.humidityThreshold = humidityThreshold
            device.autoMode = autoMode
            device.updateTime = LocalDateTime.now()
            device.lastCommunicationTime = LocalDateTime.now()
            deviceRepository.save(device)
            
            return true
        } catch (e: Exception) {
            logger.error("设置喷雾参数失败: ${device.ip}", e)
            return false
        } finally {
            client.disconnect()
        }
    }
    
    /**
     * 获取设备状态
     * 
     * @param id 设备ID
     * @return 是否成功
     */
    suspend fun getDeviceStatus(id: Long): Boolean {
        val device = deviceRepository.findById(id).orElse(null) ?: return false
        
        // 创建客户端
        val client = createClient()
        
        try {
            // 连接设备
            val connected = client.connect(device.ip!!, 9876)
            if (!connected) {
                return false
            }
            
            // 发送获取状态命令
            val response = client.getStatus()
            
            // 检查响应
            if (response == null || response.size < 3) {
                return false
            }
            
            // 解析响应命令码
            val responseCode = ((response[0].toInt() and 0xFF) shl 8) or (response[1].toInt() and 0xFF)
            
            // 检查响应命令码
            if (responseCode != SprayConstants.CMD_GET_RELTIMESTATUS_RE) {
                return false
            }
            
            // 解析设备状态
            val status = response[2].toInt() and 0xFF
            
            // 解析错误码
            val errorCode = if (response.size >= 5) {
                ((response[3].toInt() and 0xFF) shl 8) or (response[4].toInt() and 0xFF)
            } else {
                SprayConstants.ERROR_NONE
            }
            
            // 解析水箱容量
            val waterLevel = if (response.size >= 8) {
                response[7].toInt() and 0xFF
            } else {
                0
            }
            
            // 更新设备状态
            device.status = status
            device.errorCode = errorCode
            device.waterLevel = waterLevel
            device.updateTime = LocalDateTime.now()
            device.lastCommunicationTime = LocalDateTime.now()
            deviceRepository.save(device)
            
            return true
        } catch (e: Exception) {
            logger.error("获取设备状态失败: ${device.ip}", e)
            return false
        } finally {
            client.disconnect()
        }
    }
    
    /**
     * 创建喷雾客户端
     * 
     * @return 喷雾客户端
     */
    private fun createClient(): SprayClient {
        return SprayClient(
            vertx = vertx,
            protocolDecoder = protocolDecoder,
            protocolEncoder = protocolEncoder,
            sprayProtocolHandler = sprayProtocolHandler,
            loggingDecoder = loggingDecoder,
            enableLogging = true
        )
    }
    
    /**
     * 广播消息到所有在线设备
     * 
     * @param message 消息内容
     * @return 成功发送的设备数量
     */
    fun broadcastMessage(message: ByteArray): Int {
        return tcpServer.broadcastMessage(message)
    }
    
    /**
     * 向指定设备发送消息
     * 
     * @param id 设备ID
     * @param message 消息内容
     * @return 是否发送成功
     */
    fun sendMessage(id: Long, message: ByteArray): Boolean {
        val device = deviceRepository.findById(id).orElse(null) ?: return false
        
        // 获取设备IP
        val ip = device.ip ?: return false
        
        // 查找客户端ID
        val clientIds = tcpServer.getClientIds()
        val clientId = clientIds.find { it.startsWith(ip) } ?: return false
        
        // 发送消息
        return tcpServer.sendMessage(clientId, message)
    }
    
    /**
     * 删除设备
     * 
     * @param id 设备ID
     * @return 是否删除成功
     */
    fun deleteDevice(id: Long): Boolean {
        try {
            deviceRepository.deleteById(id)
            return true
        } catch (e: Exception) {
            logger.error("删除设备失败: $id", e)
            return false
        }
    }
    
    /**
     * 清空所有设备
     * 
     * @return 是否清空成功
     */
    fun clearAllDevices(): Boolean {
        try {
            deviceRepository.deleteAll()
            return true
        } catch (e: Exception) {
            logger.error("清空设备失败", e)
            return false
        }
    }
}