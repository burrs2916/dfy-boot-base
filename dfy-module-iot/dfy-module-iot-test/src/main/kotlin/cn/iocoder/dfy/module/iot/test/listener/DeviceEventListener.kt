package cn.iocoder.dfy.module.iot.test.listener

import cn.iocoder.dfy.module.iot.test.model.CommunicationDirection
import cn.iocoder.dfy.module.iot.test.processor.MessageListener
import cn.iocoder.dfy.module.iot.test.service.DeviceDataService
import cn.iocoder.dfy.module.iot.test.service.DeviceDiscoveryListener
import cn.iocoder.dfy.module.iot.test.utils.DeviceInfo
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * 设备事件监听器
 * 
 * 监听设备发现和消息事件，并将其持久化到数据库
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Component
class DeviceEventListener(private val deviceDataService: DeviceDataService) : 
    DeviceDiscoveryListener, MessageListener {
    
    private val logger = LoggerFactory.getLogger(DeviceEventListener::class.java)
    private val objectMapper = ObjectMapper()
    
    /**
     * 处理设备发现事件
     * 
     * @param deviceInfo 发现的设备信息
     */
    override fun onDeviceDiscovered(deviceInfo: DeviceInfo) {
        try {
            logger.info("发现设备: ${deviceInfo.ip}, 开放端口: ${deviceInfo.openPorts}")
            
            // 保存设备信息到数据库
            val savedDevice = deviceDataService.saveDevice(deviceInfo)
            logger.debug("设备信息已保存: ${savedDevice.id}")
        } catch (e: Exception) {
            logger.error("处理设备发现事件失败", e)
        }
    }
    
    /**
     * 处理收到的消息
     * 
     * @param clientId 客户端ID
     * @param message 解析后的消息对象
     */
    override fun onMessageReceived(clientId: String, message: Any) {
        try {
            // 从客户端ID中提取IP地址
            val deviceIp = clientId.split(":")[0]
            
            // 将消息对象转换为字符串
            val messageStr = when (message) {
                is String -> message
                else -> objectMapper.writeValueAsString(message)
            }
            
            logger.info("收到客户端消息: $clientId, 内容: $messageStr")
            
            // 记录入站消息
            deviceDataService.logInboundMessage(
                deviceIp = deviceIp,
                message = messageStr,
                format = determineMessageFormat(message)
            )
        } catch (e: Exception) {
            logger.error("处理收到的消息失败", e)
        }
    }
    
    /**
     * 记录发送的消息
     * 
     * @param clientId 客户端ID
     * @param message 消息对象
     */
    fun logOutboundMessage(clientId: String, message: Any) {
        try {
            // 从客户端ID中提取IP地址
            val deviceIp = clientId.split(":")[0]
            
            // 将消息对象转换为字符串
            val messageStr = when (message) {
                is String -> message
                else -> objectMapper.writeValueAsString(message)
            }
            
            // 记录出站消息
            deviceDataService.logOutboundMessage(
                deviceIp = deviceIp,
                message = messageStr,
                format = determineMessageFormat(message)
            )
        } catch (e: Exception) {
            logger.error("记录发送的消息失败", e)
        }
    }
    
    /**
     * 确定消息格式
     * 
     * @param message 消息对象
     * @return 消息格式字符串
     */
    private fun determineMessageFormat(message: Any): String {
        return when (message) {
            is String -> {
                if (message.trim().startsWith("{") && message.trim().endsWith("}")) {
                    "JSON"
                } else if (message.trim().startsWith("<") && message.trim().endsWith(">")) {
                    "XML"
                } else {
                    "TEXT"
                }
            }
            is Map<*, *> -> "JSON"
            is ByteArray -> "BINARY"
            else -> "UNKNOWN"
        }
    }
}