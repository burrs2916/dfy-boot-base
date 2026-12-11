package cn.iocoder.dfy.module.iot.test.server

import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetServer
import io.vertx.core.net.NetServerOptions
import io.vertx.core.net.NetSocket
import io.vertx.core.parsetools.RecordParser
import io.vertx.kotlin.coroutines.await
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import java.nio.ByteOrder
import java.nio.charset.Charset
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * TCP服务器实现类
 * 
 * 基于Vert.x实现的TCP服务器，支持处理粘包/拆包问题，
 * 可以接收客户端消息并进行解析处理，返回响应
 * 
 * @author lwc
 * @date 2023-07-05
 */
class TcpServer(
    private val vertx: Vertx,
    private val config: TcpServerConfig
) {
    private val logger = LoggerFactory.getLogger(TcpServer::class.java)
    private var server: NetServer? = null
    private val clients = ConcurrentHashMap<String, NetSocket>()
    private val messageHandlers = mutableListOf<MessageHandler>()
    private val connectionHandlers = mutableListOf<ConnectionHandler>()
    
    /**
     * 启动TCP服务器
     * 
     * @return 启动成功返回true，否则返回false
     */
    suspend fun start(): Boolean {
        return try {
            val options = NetServerOptions()
                .setPort(config.port)
                .setHost(config.host)
                .setIdleTimeout(config.idleTimeout)
            
            server = vertx.createNetServer(options)
            
            server?.connectHandler { socket ->
                handleNewConnection(socket)
            }
            
            server?.listen()?.await()
            
            logger.info("TCP服务器启动成功，监听 ${config.host}:${config.port}")
            true
        } catch (e: Exception) {
            logger.error("TCP服务器启动失败", e)
            false
        }
    }
    
    /**
     * 停止TCP服务器
     */
    suspend fun stop() {
        try {
            clients.values.forEach { it.close() }
            clients.clear()
            
            server?.close()?.await()
            server = null
            
            logger.info("TCP服务器已停止")
        } catch (e: Exception) {
            logger.error("停止TCP服务器时发生错误", e)
        }
    }
    
    /**
     * 处理新的客户端连接
     * 
     * @param socket 客户端Socket连接
     */
    private fun handleNewConnection(socket: NetSocket) {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        clients[clientId] = socket
        
        logger.info("新客户端连接: $clientId")
        
        // 通知连接处理器
        connectionHandlers.forEach { handler ->
            try {
                handler.onConnect(clientId, socket)
            } catch (e: Exception) {
                logger.error("执行连接处理器时发生错误", e)
            }
        }
        
        // 根据配置的消息格式创建相应的解析器
        val parser = when (config.messageFormat) {
            MessageFormat.LENGTH_FIELD -> createLengthFieldParser(socket)
            MessageFormat.DELIMITER -> createDelimiterParser(socket)
            MessageFormat.FIXED_LENGTH -> createFixedLengthParser(socket)
            MessageFormat.RAW -> createRawParser(socket)
        }
        
        // 设置异常处理器
        socket.exceptionHandler { e ->
            logger.error("客户端连接异常: $clientId", e)
        }
        
        // 设置关闭处理器
        socket.closeHandler {
            logger.info("客户端断开连接: $clientId")
            clients.remove(clientId)
            
            // 通知连接处理器
            connectionHandlers.forEach { handler ->
                try {
                    handler.onDisconnect(clientId)
                } catch (e: Exception) {
                    logger.error("执行断开连接处理器时发生错误", e)
                }
            }
        }
    }
    
    /**
     * 创建基于长度字段的消息解析器
     * 
     * 适用于消息格式为：[长度字段][消息内容]的情况
     * 长度字段指定了消息内容的长度
     * 
     * @param socket 客户端Socket连接
     * @return RecordParser解析器
     */
    private fun createLengthFieldParser(socket: NetSocket): RecordParser {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        
        // 创建解析器，先读取长度字段
        val parser = RecordParser.newFixed(config.lengthFieldLength, socket)
        
        parser.handler { lengthBuffer ->
            try {
                // 解析长度字段
                val length = when (config.lengthFieldLength) {
                    1 -> lengthBuffer.getByte(0).toInt() and 0xFF
                    2 -> {
                        if (config.byteOrder == ByteOrder.BIG_ENDIAN) {
                            lengthBuffer.getShort(0).toInt() and 0xFFFF
                        } else {
                            lengthBuffer.getShortLE(0).toInt() and 0xFFFF
                        }
                    }
                    4 -> {
                        if (config.byteOrder == ByteOrder.BIG_ENDIAN) {
                            lengthBuffer.getInt(0)
                        } else {
                            lengthBuffer.getIntLE(0)
                        }
                    }
                    else -> throw IllegalArgumentException("不支持的长度字段长度: ${config.lengthFieldLength}")
                }
                
                // 检查长度是否合法
                if (length <= 0 || length > config.maxMessageSize) {
                    logger.warn("收到非法消息长度: $length，客户端: $clientId")
                    return@handler
                }
                
                // 切换到读取消息内容
                parser.fixedSizeMode(length)
                
            } catch (e: Exception) {
                logger.error("解析长度字段时发生错误，客户端: $clientId", e)
            }
        }
        
        // 设置消息内容处理器
        parser.handler { contentBuffer ->
            try {
                // 处理完整消息
                processMessage(clientId, socket, contentBuffer)
                
                // 重新切换到读取长度字段
                parser.fixedSizeMode(config.lengthFieldLength)
                
            } catch (e: Exception) {
                logger.error("处理消息内容时发生错误，客户端: $clientId", e)
            }
        }
        
        return parser
    }
    
    /**
     * 创建基于分隔符的消息解析器
     * 
     * 适用于消息以特定分隔符结束的情况
     * 
     * @param socket 客户端Socket连接
     * @return RecordParser解析器
     */
    private fun createDelimiterParser(socket: NetSocket): RecordParser {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        
        // 创建基于分隔符的解析器
        val parser = RecordParser.newDelimited(
            Buffer.buffer(config.delimiter),
            socket
        )
        
        parser.handler { buffer ->
            try {
                // 处理完整消息
                processMessage(clientId, socket, buffer)
            } catch (e: Exception) {
                logger.error("处理分隔符消息时发生错误，客户端: $clientId", e)
            }
        }
        
        return parser
    }
    
    /**
     * 创建固定长度的消息解析器
     * 
     * 适用于所有消息长度都相同的情况
     * 
     * @param socket 客户端Socket连接
     * @return RecordParser解析器
     */
    private fun createFixedLengthParser(socket: NetSocket): RecordParser {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        
        // 创建固定长度的解析器
        val parser = RecordParser.newFixed(config.fixedMessageLength, socket)
        
        parser.handler { buffer ->
            try {
                // 处理完整消息
                processMessage(clientId, socket, buffer)
            } catch (e: Exception) {
                logger.error("处理固定长度消息时发生错误，客户端: $clientId", e)
            }
        }
        
        return parser
    }
    
    /**
     * 创建原始数据解析器
     * 
     * 不进行任何解析，直接处理收到的每个数据包
     * 
     * @param socket 客户端Socket连接
     * @return RecordParser解析器(实际上不使用解析功能)
     */
    private fun createRawParser(socket: NetSocket): RecordParser {
        val clientId = "${socket.remoteAddress().host()}:${socket.remoteAddress().port()}"
        
        // 直接设置数据处理器
        socket.handler { buffer ->
            try {
                // 处理原始数据
                processMessage(clientId, socket, buffer)
            } catch (e: Exception) {
                logger.error("处理原始数据时发生错误，客户端: $clientId", e)
            }
        }
        
        // 返回一个空的解析器，实际上不会使用
        return RecordParser.newDelimited("\n", socket)
    }
    
    /**
     * 处理完整的消息
     * 
     * @param clientId 客户端ID
     * @param socket 客户端Socket连接
     * @param buffer 消息内容
     */
    private fun processMessage(clientId: String, socket: NetSocket, buffer: Buffer) {
        // 解码消息
        val message = decodeMessage(buffer)
        
        logger.debug("收到客户端消息: $clientId, 长度: ${buffer.length()}, 内容: $message")
        
        // 创建消息上下文
        val context = MessageContext(
            clientId = clientId,
            socket = socket,
            rawMessage = buffer,
            decodedMessage = message
        )
        
        // 通知所有消息处理器
        CoroutineScope(Dispatchers.IO).launch {
            for (handler in messageHandlers) {
                try {
                    handler.onMessage(context)
                    
                    // 如果消息已处理，不再继续
                    if (context.isHandled) {
                        break
                    }
                } catch (e: Exception) {
                    logger.error("执行消息处理器时发生错误", e)
                }
            }
            
            // 如果没有处理器处理此消息，记录日志
            if (!context.isHandled) {
                logger.warn("没有处理器处理客户端消息: $clientId")
            }
        }
    }
    
    /**
     * 解码消息内容
     * 
     * @param buffer 原始消息Buffer
     * @return 解码后的消息字符串
     */
    private fun decodeMessage(buffer: Buffer): String {
        return try {
            buffer.toString(Charset.forName(config.charset))
        } catch (e: Exception) {
            logger.error("解码消息失败", e)
            buffer.toString() // 使用默认字符集作为回退
        }
    }
    
    /**
     * 向指定客户端发送消息
     * 
     * @param clientId 客户端ID
     * @param message 要发送的消息
     * @return 发送成功返回true，否则返回false
     */
    fun sendMessage(clientId: String, message: String): Boolean {
        val socket = clients[clientId] ?: return false
        
        try {
            // 编码消息
            val buffer = Buffer.buffer(message.toByteArray(Charset.forName(config.charset)))
            
            // 发送消息
            socket.write(buffer)
            return true
        } catch (e: Exception) {
            logger.error("向客户端发送消息失败: $clientId", e)
            return false
        }
    }
    
    /**
     * 向指定客户端发送二进制消息
     * 
     * @param clientId 客户端ID
     * @param buffer 要发送的二进制数据
     * @return 发送成功返回true，否则返回false
     */
    fun sendBuffer(clientId: String, buffer: Buffer): Boolean {
        val socket = clients[clientId] ?: return false
        
        try {
            socket.write(buffer)
            return true
        } catch (e: Exception) {
            logger.error("向客户端发送二进制消息失败: $clientId", e)
            return false
        }
    }
    
    /**
     * 广播消息给所有连接的客户端
     * 
     * @param message 要广播的消息
     * @return 成功发送的客户端数量
     */
    fun broadcastMessage(message: String): Int {
        var successCount = 0
        
        clients.keys.forEach { clientId ->
            if (sendMessage(clientId, message)) {
                successCount++
            }
        }
        
        return successCount
    }
    
    /**
     * 添加消息处理器
     * 
     * @param handler 消息处理器
     */
    fun addMessageHandler(handler: MessageHandler) {
        messageHandlers.add(handler)
    }
    
    /**
     * 移除消息处理器
     * 
     * @param handler 消息处理器
     * @return 移除成功返回true，否则返回false
     */
    fun removeMessageHandler(handler: MessageHandler): Boolean {
        return messageHandlers.remove(handler)
    }
    
    /**
     * 添加连接处理器
     * 
     * @param handler 连接处理器
     */
    fun addConnectionHandler(handler: ConnectionHandler) {
        connectionHandlers.add(handler)
    }
    
    /**
     * 移除连接处理器
     * 
     * @param handler 连接处理器
     * @return 移除成功返回true，否则返回false
     */
    fun removeConnectionHandler(handler: ConnectionHandler): Boolean {
        return connectionHandlers.remove(handler)
    }
    
    /**
     * 获取当前连接的客户端数量
     * 
     * @return 客户端数量
     */
    fun getClientCount(): Int {
        return clients.size
    }
    
    /**
     * 获取所有连接的客户端ID
     * 
     * @return 客户端ID列表
     */
    fun getClientIds(): List<String> {
        return clients.keys.toList()
    }
}

/**
 * TCP服务器配置类
 * 
 * @property port 服务器监听端口
 * @property host 服务器监听地址
 * @property idleTimeout 空闲超时时间(秒)
 * @property bufferSize 缓冲区大小(字节)
 * @property maxMessageSize 最大消息大小(字节)
 * @property messageFormat 消息格式
 * @property charset 字符集
 * @property lengthFieldLength 长度字段长度(字节)
 * @property byteOrder 字节序
 * @property delimiter 消息分隔符
 * @property fixedMessageLength 固定消息长度(字节)
 */
data class TcpServerConfig(
    val port: Int = 9000,
    val host: String = "0.0.0.0",
    val idleTimeout: Int = 300,
    val bufferSize: Int = 4096,
    val maxMessageSize: Int = 1048576, // 1MB
    val messageFormat: MessageFormat = MessageFormat.LENGTH_FIELD,
    val charset: String = "UTF-8",
    val lengthFieldLength: Int = 4,
    val byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN,
    val delimiter: ByteArray = byteArrayOf(13, 10), // CR+LF
    val fixedMessageLength: Int = 1024
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TcpServerConfig

        if (port != other.port) return false
        if (host != other.host) return false
        if (idleTimeout != other.idleTimeout) return false
        if (bufferSize != other.bufferSize) return false
        if (maxMessageSize != other.maxMessageSize) return false
        if (messageFormat != other.messageFormat) return false
        if (charset != other.charset) return false
        if (lengthFieldLength != other.lengthFieldLength) return false
        if (byteOrder != other.byteOrder) return false
        if (!delimiter.contentEquals(other.delimiter)) return false
        if (fixedMessageLength != other.fixedMessageLength) return false

        return true
    }

    override fun hashCode(): Int {
        var result = port
        result = 31 * result + host.hashCode()
        result = 31 * result + idleTimeout
        result = 31 * result + bufferSize
        result = 31 * result + maxMessageSize
        result = 31 * result + messageFormat.hashCode()
        result = 31 * result + charset.hashCode()
        result = 31 * result + lengthFieldLength
        result = 31 * result + byteOrder.hashCode()
        result = 31 * result + delimiter.contentHashCode()
        result = 31 * result + fixedMessageLength
        return result
    }
}

/**
 * 消息格式枚举
 */
enum class MessageFormat {
    LENGTH_FIELD,  // 长度字段前缀
    DELIMITER,     // 分隔符
    FIXED_LENGTH,  // 固定长度
    RAW            // 原始数据
}

/**
 * 消息上下文类
 * 
 * @property clientId 客户端ID
 * @property socket 客户端Socket连接
 * @property rawMessage 原始消息Buffer
 * @property decodedMessage 解码后的消息
 * @property isHandled 消息是否已处理
 * @property attributes 附加属性
 */
data class MessageContext(
    val clientId: String,
    val socket: NetSocket,
    val rawMessage: Buffer,
    val decodedMessage: String,
    var isHandled: Boolean = false,
    val attributes: MutableMap<String, Any> = mutableMapOf()
)

/**
 * 消息处理器接口
 */
interface MessageHandler {
    /**
     * 处理收到的消息
     * 
     * @param context 消息上下文
     */
    suspend fun onMessage(context: MessageContext)
}

/**
 * 连接处理器接口
 */
interface ConnectionHandler {
    /**
     * 处理新的客户端连接
     * 
     * @param clientId 客户端ID
     * @param socket 客户端Socket连接
     */
    fun onConnect(clientId: String, socket: NetSocket)
    
    /**
     * 处理客户端断开连接
     * 
     * @param clientId 客户端ID
     */
    fun onDisconnect(clientId: String)
}
