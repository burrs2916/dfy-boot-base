package cn.iocoder.dfy.module.iot.spray.processor

import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolMsg
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayConstants
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayProtocolHandler
import cn.iocoder.dfy.module.iot.spray.utils.HexUtils
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetSocket
import org.slf4j.LoggerFactory

/**
 * 消息处理器
 * 
 * 处理接收到的协议消息，并根据消息类型分发到不同的处理方法
 * 
 * @author lwc
 * @date 2023-07-05
 */
class MessageProcessor(
    private val sprayProtocolHandler: SprayProtocolHandler,
    private val hexUtils: HexUtils
) {
    private val logger = LoggerFactory.getLogger(MessageProcessor::class.java)
    
    // 设备状态监听器
    private var deviceStatusListener: ((String, Int) -> Unit)? = null
    
    // 喷雾参数监听器
    private var sprayParamsListener: ((String, Map<String, Any>) -> Unit)? = null
    
    /**
     * 处理接收到的协议消息
     * 
     * @param msg 协议消息
     * @param socket 客户端Socket
     */
    fun processMessage(msg: ProtocolMsg, socket: NetSocket) {
        try {
            // 获取客户端ID
            val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
            
            // 获取命令码
            val commandCode = msg.getCmd()
            
            logger.debug("收到客户端 $clientId 的消息，命令码: 0x${commandCode.toString(16)}")
            
            // 根据命令码分发处理
            when (commandCode) {
                SprayConstants.CMD_HEARTBEAT -> handleHeartbeat(msg, socket)
                SprayConstants.CMD_GET_DATE -> handleGetDate(msg, socket)
                SprayConstants.CMD_VERSION -> handleGetVersion(msg, socket)
                SprayConstants.CMD_GET_ALL_INFO -> handleGetAllInfo(msg, socket)
                SprayConstants.CMD_GET_RELTIMESTATUS -> handleGetStatus(msg, socket)
                SprayConstants.CMD_START_SPRAY -> handleStartSpray(msg, socket)
                SprayConstants.CMD_STOP_SPRAY -> handleStopSpray(msg, socket)
                SprayConstants.CMD_SET_SPRAY_PARAMS -> handleSetParams(msg, socket)
                SprayConstants.CMD_GET_SPRAY_PARAMS -> handleGetParams(msg, socket)
                else -> handleUnknownCommand(msg, socket)
            }
        } catch (e: Exception) {
            logger.error("处理消息时出错", e)
        }
    }
    
    /**
     * 处理心跳消息
     */
    private fun handleHeartbeat(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        logger.debug("处理心跳消息: $clientId")
        
        // 生成响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
        }
    }
    
    /**
     * 处理获取日期消息
     */
    private fun handleGetDate(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        logger.debug("处理获取日期消息: $clientId")
        
        // 生成响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
        }
    }
    
    /**
     * 处理获取版本消息
     */
    private fun handleGetVersion(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        logger.debug("处理获取版本消息: $clientId")
        
        // 生成响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
        }
    }
    
    /**
     * 处理获取所有信息消息
     */
    private fun handleGetAllInfo(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        logger.debug("处理获取所有信息消息: $clientId")
        
        // 生成响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
        }
    }
    
    /**
     * 处理获取状态消息
     */
    private fun handleGetStatus(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        logger.debug("处理获取状态消息: $clientId")
        
        // 生成响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
            
            // 如果有状态监听器，通知状态变化
            if (response.size > 2) {
                val status = response[2].toInt() and 0xFF
                deviceStatusListener?.invoke(clientId, status)
            }
        }
    }
    
    /**
     * 处理启动喷雾消息
     */
    private fun handleStartSpray(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        logger.debug("处理启动喷雾消息: $clientId")
        
        // 生成响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
            
            // 通知状态变化为喷雾中
            deviceStatusListener?.invoke(clientId, SprayConstants.STATUS_SPRAYING)
        }
    }
    
    /**
     * 处理停止喷雾消息
     */
    private fun handleStopSpray(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        logger.debug("处理停止喷雾消息: $clientId")
        
        // 生成响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
            
            // 通知状态变化为在线
            deviceStatusListener?.invoke(clientId, SprayConstants.STATUS_ONLINE)
        }
    }
    
    /**
     * 处理设置参数消息
     */
    private fun handleSetParams(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        logger.debug("处理设置参数消息: $clientId")
        
        // 解析参数
        val params = parseSprayParams(msg.body)
        
        // 生成响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
            
            // 通知参数变化
            sprayParamsListener?.invoke(clientId, params)
        }
    }
    
    /**
     * 处理获取参数消息
     */
    private fun handleGetParams(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        logger.debug("处理获取参数消息: $clientId")
        
        // 生成响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
        }
    }
    
    /**
     * 处理未知命令
     */
    private fun handleUnknownCommand(msg: ProtocolMsg, socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        val commandCode = msg.getCmd()
        logger.warn("收到未知命令: 0x${commandCode.toString(16)} 来自 $clientId")
        
        // 尝试生成通用响应
        val response = sprayProtocolHandler.processMessage(msg.body)
        if (response != null) {
            socket.write(Buffer.buffer(response))
        }
    }
    
    /**
     * 解析喷雾参数
     * 
     * @param data 消息数据
     * @return 参数Map
     */
    private fun parseSprayParams(data: ByteArray): Map<String, Any> {
        val params = mutableMapOf<String, Any>()
        
        if (data.size >= 10) {
            // 跳过命令码（2字节）
            
            // 喷雾强度
            if (data.size > 2) {
                params["intensity"] = data[2].toInt() and 0xFF
            }
            
            // 喷雾间隔（秒）
            if (data.size > 4) {
                params["interval"] = ((data[3].toInt() and 0xFF) shl 8) or (data[4].toInt() and 0xFF)
            }
            
            // 喷雾持续时间（秒）
            if (data.size > 6) {
                params["duration"] = ((data[5].toInt() and 0xFF) shl 8) or (data[6].toInt() and 0xFF)
            }
            
            // 温度阈值
            if (data.size > 8) {
                val temp = ((data[7].toInt() and 0xFF) shl 8) or (data[8].toInt() and 0xFF)
                params["temperatureThreshold"] = temp / 10.0f
            }
            
            // 湿度阈值
            if (data.size > 10) {
                params["humidityThreshold"] = ((data[9].toInt() and 0xFF) shl 8) or (data[10].toInt() and 0xFF)
            }
            
            // 自动模式
            if (data.size > 11) {
                params["autoMode"] = data[11].toInt() and 0xFF == 1
            }
        }
        
        return params
    }
    
    /**
     * 设置设备状态监听器
     * 
     * @param listener 监听器函数
     */
    fun setDeviceStatusListener(listener: (String, Int) -> Unit) {
        this.deviceStatusListener = listener
    }
    
    /**
     * 设置喷雾参数监听器
     * 
     * @param listener 监听器函数
     */
    fun setSprayParamsListener(listener: (String, Map<String, Any>) -> Unit) {
        this.sprayParamsListener = listener
    }
}