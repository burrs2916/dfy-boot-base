package cn.iocoder.dfy.module.iot.test.service

import cn.iocoder.dfy.module.iot.test.model.CommunicationDirection
import cn.iocoder.dfy.module.iot.test.model.CommunicationLogEntity
import cn.iocoder.dfy.module.iot.test.model.DeviceEntity
import cn.iocoder.dfy.module.iot.test.repository.CommunicationLogRepository
import cn.iocoder.dfy.module.iot.test.repository.DeviceRepository
import cn.iocoder.dfy.module.iot.test.utils.DeviceInfo
import cn.iocoder.dfy.module.iot.test.utils.DeviceStatus
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

/**
 * 设备数据服务实现类
 * 
 * 提供设备信息和通信日志的持久化操作
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Service
class DeviceDataService(
    private val deviceRepository: DeviceRepository,
    private val communicationLogRepository: CommunicationLogRepository
) {
    private val logger = LoggerFactory.getLogger(DeviceDataService::class.java)
    private val objectMapper = ObjectMapper()
    
    /**
     * 保存设备信息
     * 
     * @param deviceInfo 设备信息
     * @return 保存后的设备实体
     */
    @Transactional
    fun saveDevice(deviceInfo: DeviceInfo): DeviceEntity {
        // 检查设备是否已存在
        val existingDevice = deviceRepository.findByIp(deviceInfo.ip)
        
        if (existingDevice != null) {
            // 更新现有设备信息
            existingDevice.status = deviceInfo.status.name
            existingDevice.openPorts = deviceInfo.openPorts.joinToString(",")
            existingDevice.lastCommunicationTime = LocalDateTime.now()
            
            // 更新元数据
            if (deviceInfo.metadata.isNotEmpty()) {
                existingDevice.metadata = objectMapper.writeValueAsString(deviceInfo.metadata)
            }
            
            return deviceRepository.save(existingDevice)
        } else {
            // 创建新设备
            val deviceEntity = DeviceEntity(
                ip = deviceInfo.ip,
                status = deviceInfo.status.name,
                openPorts = deviceInfo.openPorts.joinToString(","),
                connectionType = deviceInfo.connectionType.name,
                lastCommunicationTime = LocalDateTime.now()
            )
            
            // 设置元数据
            if (deviceInfo.metadata.isNotEmpty()) {
                deviceEntity.metadata = objectMapper.writeValueAsString(deviceInfo.metadata)
            }
            
            return deviceRepository.save(deviceEntity)
        }
    }
    
    /**
     * 记录通信日志
     * 
     * @param deviceId 设备ID
     * @param deviceIp 设备IP地址
     * @param direction 通信方向
     * @param message 消息内容
     * @param rawMessage 原始消息内容
     * @param format 消息格式
     * @return 保存后的通信日志实体
     */
    @Transactional
    fun logCommunication(
        deviceId: Long,
        deviceIp: String,
        direction: CommunicationDirection,
        message: String,
        rawMessage: String? = null,
        format: String? = null
    ): CommunicationLogEntity {
        val logEntity = CommunicationLogEntity(
            deviceId = deviceId,
            deviceIp = deviceIp,
            direction = direction.name,
            message = message,
            rawMessage = rawMessage,
            format = format
        )
        
        return communicationLogRepository.save(logEntity)
    }
    
    /**
     * 记录入站消息
     * 
     * @param deviceIp 设备IP地址
     * @param message 消息内容
     * @param rawMessage 原始消息内容
     * @param format 消息格式
     */
    @Transactional
    fun logInboundMessage(
        deviceIp: String,
        message: String,
        rawMessage: String? = null,
        format: String? = null
    ) {
        try {
            // 查找设备
            val device = deviceRepository.findByIp(deviceIp)
            
            if (device != null) {
                // 更新设备最后通信时间
                device.lastCommunicationTime = LocalDateTime.now()
                device.status = DeviceStatus.ONLINE.name
                deviceRepository.save(device)
                
                // 记录通信日志
                logCommunication(
                    deviceId = device.id!!,
                    deviceIp = deviceIp,
                    direction = CommunicationDirection.INBOUND,
                    message = message,
                    rawMessage = rawMessage,
                    format = format
                )
            } else {
                logger.warn("尝试记录未知设备的入站消息: $deviceIp")
            }
        } catch (e: Exception) {
            logger.error("记录入站消息失败", e)
        }
    }
    
    /**
     * 记录出站消息
     * 
     * @param deviceIp 设备IP地址
     * @param message 消息内容
     * @param rawMessage 原始消息内容
     * @param format 消息格式
     */
    @Transactional
    fun logOutboundMessage(
        deviceIp: String,
        message: String,
        rawMessage: String? = null,
        format: String? = null
    ) {
        try {
            // 查找设备
            val device = deviceRepository.findByIp(deviceIp)
            
            if (device != null) {
                // 更新设备最后通信时间
                device.lastCommunicationTime = LocalDateTime.now()
                deviceRepository.save(device)
                
                // 记录通信日志
                logCommunication(
                    deviceId = device.id!!,
                    deviceIp = deviceIp,
                    direction = CommunicationDirection.OUTBOUND,
                    message = message,
                    rawMessage = rawMessage,
                    format = format
                )
            } else {
                logger.warn("尝试记录未知设备的出站消息: $deviceIp")
            }
        } catch (e: Exception) {
            logger.error("记录出站消息失败", e)
        }
    }
    
    /**
     * 获取设备列表
     * 
     * @return 设备实体列表
     */
    fun getAllDevices(): List<DeviceEntity> {
        return deviceRepository.findAll()
    }
    
    /**
     * 获取在线设备列表
     * 
     * @return 在线设备实体列表
     */
    fun getOnlineDevices(): List<DeviceEntity> {
        return deviceRepository.findByStatus(DeviceStatus.ONLINE.name)
    }
    
    /**
     * 获取设备通信日志
     * 
     * @param deviceId 设备ID
     * @return 通信日志实体列表
     */
    fun getDeviceCommunicationLogs(deviceId: Long): List<CommunicationLogEntity> {
        return communicationLogRepository.findByDeviceId(deviceId)
    }
    
    /**
     * 获取设备通信日志
     * 
     * @param deviceIp 设备IP地址
     * @return 通信日志实体列表
     */
    fun getDeviceCommunicationLogsByIp(deviceIp: String): List<CommunicationLogEntity> {
        return communicationLogRepository.findByDeviceIp(deviceIp)
    }
    
    /**
     * 更新设备状态
     * 
     * @param deviceIp 设备IP地址
     * @param status 设备状态
     * @return 更新后的设备实体，如果设备不存在则返回null
     */
    @Transactional
    fun updateDeviceStatus(deviceIp: String, status: DeviceStatus): DeviceEntity? {
        val device = deviceRepository.findByIp(deviceIp) ?: return null
        
        device.status = status.name
        return deviceRepository.save(device)
    }
}