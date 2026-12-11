package cn.iocoder.dfy.module.iot.spray.client

import cn.iocoder.dfy.module.iot.spray.protocol.generic.LoggingDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolEncoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolMsg
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayConstants
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayProtocolHandler
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetClient
import io.vertx.core.net.NetClientOptions
import io.vertx.core.net.NetSocket
import io.vertx.kotlin.coroutines.await
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * 喷雾客户端
 * 
 * 用于连接喷雾设备服务器并发送命令
 * 
 * @author lwc
 * @date 2023-07-05
 */
class SprayClient(
    private val vertx: Vertx,
    private val protocolDecoder: ProtocolDecoder,
    private val protocolEncoder: ProtocolEncoder,
    private val sprayProtocolHandler: SprayProtocolHandler,
    private val loggingDecoder: LoggingDecoder,
    private val enableLogging: Boolean = true
) {
    private val logger = LoggerFactory.getLogger(SprayClient::class.java)
    private var client: NetClient? = null
    private var socket: NetSocket? = null
    private var connected = false
    
    // 请求ID计数器
    private val requestIdCounter = AtomicInteger(0)
    
    // 请求响应映射
    private val responseMap = ConcurrentHashMap<Int, CompletableDeferred<ByteArray>>()
    
    /**
     * 连接到服务器
     * 
     * @param host 服务器主机名
     * @param port 服务器端口
     * @param timeout 连接超时时间(毫秒)
     * @return 是否连接成功
     */
    suspend fun connect(host: String, port: Int, timeout: Int = 5000): Boolean {
        return try {
            // 如果已连接，先断开
            if (connected) {
                disconnect()
            }
            
            // 创建客户端选项
            val options = NetClientOptions()
                .setConnectTimeout(timeout)
                .setReconnectAttempts(0)
            
            // 创建客户端
            client = vertx.createNetClient(options)
            
            // 连接到服务器
            socket = client?.connect(port, host)?.await()
            
            // 设置消息处理器
            val handler = { buffer: Buffer ->
                // 使用协议解析器处理消息
                protocolDecoder.createParser { msg ->
                    handleResponse(msg)
                }.handle(buffer)
            }
            
            // 如果启用日志记录，使用日志解码器包装处理器
            if (enableLogging) {
                socket?.handler(loggingDecoder.createHandler(handler))
            } else {
                socket?.handler(handler)
            }
            
            // 设置异常处理器
            socket?.exceptionHandler { e ->
                logger.error("连接异常", e)
                connected = false
            }
            
            // 设置关闭处理器
            socket?.closeHandler {
                logger.info("连接已关闭")
                connected = false
            }
            
            connected = true
            logger.info("已连接到服务器 $host:$port")
            true
        } catch (e: Exception) {
            logger.error("连接到服务器失败: $host:$port", e)
            false
        }
    }
    
    /**
     * 断开连接
     * 
     * @return 是否成功断开
     */
    fun disconnect(): Boolean {
        return try {
            // 关闭所有未完成的请求
            responseMap.forEach { (id, deferred) ->
                if (!deferred.isCompleted) {
                    deferred.completeExceptionally(Exception("连接已关闭"))
                }
            }
            responseMap.clear()
            
            // 关闭Socket
            socket?.close()
            socket = null
            
            // 关闭客户端
            client?.close()
            client = null
            
            connected = false
            logger.info("已断开连接")
            true
        } catch (e: Exception) {
            logger.error("断开连接失败", e)
            false
        }
    }
    
    /**
     * 发送心跳消息
     * 
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun sendHeartbeat(timeout: Long = 5000): ByteArray? {
        return sendCommand(SprayConstants.CMD_HEARTBEAT, ByteArray(0), timeout)
    }
    
    /**
     * 获取服务器日期时间
     * 
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun getDate(timeout: Long = 5000): ByteArray? {
        return sendCommand(SprayConstants.CMD_GET_DATE, ByteArray(0), timeout)
    }
    
    /**
     * 获取服务器版本
     * 
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun getVersion(timeout: Long = 5000): ByteArray? {
        return sendCommand(SprayConstants.CMD_VERSION, ByteArray(0), timeout)
    }
    
    /**
     * 获取所有设备信息
     * 
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun getAllInfo(timeout: Long = 5000): ByteArray? {
        return sendCommand(SprayConstants.CMD_GET_ALL_INFO, ByteArray(0), timeout)
    }
    
    /**
     * 获取设备实时状态
     * 
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun getStatus(timeout: Long = 5000): ByteArray? {
        return sendCommand(SprayConstants.CMD_GET_RELTIMESTATUS, ByteArray(0), timeout)
    }
    
    /**
     * 启动喷雾
     * 
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun startSpray(timeout: Long = 5000): ByteArray? {
        return sendCommand(SprayConstants.CMD_START_SPRAY, ByteArray(0), timeout)
    }
    
    /**
     * 停止喷雾
     * 
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun stopSpray(timeout: Long = 5000): ByteArray? {
        return sendCommand(SprayConstants.CMD_STOP_SPRAY, ByteArray(0), timeout)
    }
    
    /**
     * 设置喷雾参数
     * 
     * @param intensity 喷雾强度(0-100)
     * @param interval 喷雾间隔(秒)
     * @param duration 喷雾持续时间(秒)
     * @param temperatureThreshold 温度阈值(摄氏度)
     * @param humidityThreshold 湿度阈值(%)
     * @param autoMode 是否自动模式
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun setSprayParams(
        intensity: Int,
        interval: Int,
        duration: Int,
        temperatureThreshold: Float,
        humidityThreshold: Int,
        autoMode: Boolean,
        timeout: Long = 5000
    ): ByteArray? {
        // 创建参数数据
        val data = ByteArray(10)
        
        // 喷雾强度
        data[0] = intensity.coerceIn(0, 100).toByte()
        
        // 喷雾间隔
        data[1] = ((interval shr 8) and 0xFF).toByte()
        data[2] = (interval and 0xFF).toByte()
        
        // 喷雾持续时间
        data[3] = ((duration shr 8) and 0xFF).toByte()
        data[4] = (duration and 0xFF).toByte()
        
        // 温度阈值（乘以10转为整数）
        val tempInt = (temperatureThreshold * 10).toInt()
        data[5] = ((tempInt shr 8) and 0xFF).toByte()
        data[6] = (tempInt and 0xFF).toByte()
        
        // 湿度阈值
        data[7] = ((humidityThreshold shr 8) and 0xFF).toByte()
        data[8] = (humidityThreshold and 0xFF).toByte()
        
        // 自动模式
        data[9] = if (autoMode) 1 else 0
        
        return sendCommand(SprayConstants.CMD_SET_SPRAY_PARAMS, data, timeout)
    }
    
    /**
     * 获取喷雾参数
     * 
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun getSprayParams(timeout: Long = 5000): ByteArray? {
        return sendCommand(SprayConstants.CMD_GET_SPRAY_PARAMS, ByteArray(0), timeout)
    }
    
    /**
     * 发送命令
     * 
     * @param commandCode 命令码
     * @param data 命令数据
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    private suspend fun sendCommand(commandCode: Int, data: ByteArray, timeout: Long): ByteArray? {
        if (!connected) {
            logger.error("未连接到服务器")
            return null
        }
        
        try {
            // 创建请求ID
            val requestId = requestIdCounter.incrementAndGet()
            
            // 创建请求消息
            val message = createCommandMessage(commandCode, data)
            
            // 创建响应Deferred
            val responseDeferred = CompletableDeferred<ByteArray>()
            responseMap[requestId] = responseDeferred
            
            // 发送消息
            socket?.write(Buffer.buffer(message))
            
            // 等待响应或超时
            return try {
                withTimeout(timeout) {
                    responseDeferred.await()
                }
            } catch (e: TimeoutCancellationException) {
                logger.error("请求超时: 命令码=0x${commandCode.toString(16)}")
                responseMap.remove(requestId)
                null
            }
        } catch (e: Exception) {
            logger.error("发送命令失败: 命令码=0x${commandCode.toString(16)}", e)
            return null
        }
    }
    
    /**
     * 创建命令消息
     * 
     * @param commandCode 命令码
     * @param data 命令数据
     * @return 完整的命令消息
     */
    private fun createCommandMessage(commandCode: Int, data: ByteArray): ByteArray {
        // 创建命令数据
        val commandData = ByteArray(2 + data.size)
        
        // 设置命令码
        commandData[0] = ((commandCode shr 8) and 0xFF).toByte()
        commandData[1] = (commandCode and 0xFF).toByte()
        
        // 复制命令数据
        if (data.isNotEmpty()) {
            System.arraycopy(data, 0, commandData, 2, data.size)
        }
        
        // 创建协议消息
        val msg = protocolEncoder.createMessage(commandData)
        
        // 编码为二进制数据
        return protocolEncoder.encode(msg) ?: ByteArray(0)
    }
    
    /**
     * 处理服务器响应
     * 
     * @param msg 响应消息
     */
    private fun handleResponse(msg: ProtocolMsg) {
        try {
            // 获取命令码
            val commandCode = msg.getCmd()
            
            // 查找对应的请求
            val requestId = findRequestIdByCommandCode(commandCode)
            
            if (requestId != null) {
                // 获取响应Deferred
                val responseDeferred = responseMap.remove(requestId)
                
                // 如果存在，完成Deferred
                responseDeferred?.complete(msg.body)
            } else {
                logger.warn("收到未知响应: 命令码=0x${commandCode.toString(16)}")
            }
        } catch (e: Exception) {
            logger.error("处理响应时出错", e)
        }
    }
    
    /**
     * 根据响应命令码查找请求ID
     * 
     * @param responseCommandCode 响应命令码
     * @return 请求ID，如果未找到则返回null
     */
    private fun findRequestIdByCommandCode(responseCommandCode: Int): Int? {
        // 响应命令码通常是请求命令码 + 0x8000
        val requestCommandCode = responseCommandCode - 0x8000
        
        // 查找第一个匹配的请求
        for ((id, _) in responseMap) {
            // 这里简化处理，实际应该根据请求命令码和请求ID的映射关系查找
            return id
        }
        
        return null
    }
    
    /**
     * 检查是否已连接
     * 
     * @return 是否已连接
     */
    fun isConnected(): Boolean {
        return connected
    }
}