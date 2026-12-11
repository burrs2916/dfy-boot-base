package cn.iocoder.dfy.module.iot.test.processor

import cn.iocoder.dfy.module.iot.test.server.MessageContext
import cn.iocoder.dfy.module.iot.test.server.MessageHandler
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import io.vertx.core.buffer.Buffer
import org.slf4j.LoggerFactory
import java.nio.charset.Charset

/**
 * 消息处理器实现类
 * 
 * 负责解析和处理不同格式的消息，支持JSON、XML和二进制格式
 * 
 * @author lwc
 * @date 2023-07-05
 */
class MessageProcessor(
    private val config: MessageProcessorConfig
) : MessageHandler {
    private val logger = LoggerFactory.getLogger(MessageProcessor::class.java)
    private val objectMapper = ObjectMapper()
    private val messageListeners = mutableListOf<MessageListener>()
    
    /**
     * 处理收到的消息
     * 
     * @param context 消息上下文
     */
    override suspend fun onMessage(context: MessageContext) {
        try {
            // 根据配置的数据格式解析消息
            val parsedMessage = when (config.dataFormat) {
                DataFormat.JSON -> parseJsonMessage(context.decodedMessage)
                DataFormat.XML -> parseXmlMessage(context.decodedMessage)
                DataFormat.BINARY -> parseBinaryMessage(context.rawMessage)
                DataFormat.TEXT -> parseTextMessage(context.decodedMessage)
            }
            
            // 如果解析成功，通知所有监听器
            if (parsedMessage != null) {
                for (listener in messageListeners) {
                    try {
                        listener.onMessageReceived(context.clientId, parsedMessage)
                    } catch (e: Exception) {
                        logger.error("执行消息监听器时发生错误", e)
                    }
                }
                
                // 标记消息已处理
                context.isHandled = true
            }
        } catch (e: Exception) {
            logger.error("处理消息时发生错误: ${context.decodedMessage}", e)
        }
    }
    
    /**
     * 解析JSON格式消息
     * 
     * @param message JSON字符串
     * @return 解析后的Map或null(解析失败)
     */
    private fun parseJsonMessage(message: String): Any? {
        return try {
            objectMapper.readValue<Map<String, Any>>(message)
        } catch (e: Exception) {
            logger.error("解析JSON消息失败: $message", e)
            null
        }
    }
    
    /**
     * 解析XML格式消息
     * 
     * @param message XML字符串
     * @return 解析后的对象或null(解析失败)
     */
    private fun parseXmlMessage(message: String): Any? {
        // 简单实现，实际项目中可以使用JAXB或其他XML解析库
        return try {
            // 这里只是简单地将XML转换为字符串返回
            // 实际应用中应该使用XML解析库解析为对象
            message
        } catch (e: Exception) {
            logger.error("解析XML消息失败: $message", e)
            null
        }
    }
    
    /**
     * 解析二进制格式消息
     * 
     * @param buffer 二进制数据
     * @return 解析后的对象或null(解析失败)
     */
    private fun parseBinaryMessage(buffer: Buffer): Any? {
        return try {
            // 简单实现，实际项目中可以根据具体的二进制协议进行解析
            // 这里只是返回原始的二进制数据
            buffer
        } catch (e: Exception) {
            logger.error("解析二进制消息失败", e)
            null
        }
    }
    
    /**
     * 解析纯文本消息
     * 
     * @param message 文本消息
     * @return 解析后的字符串
     */
    private fun parseTextMessage(message: String): String {
        return message
    }
    
    /**
     * 编码消息为字符串
     * 
     * @param message 要编码的消息对象
     * @return 编码后的字符串
     */
    fun encodeMessage(message: Any): String {
        return when (config.dataFormat) {
            DataFormat.JSON -> encodeJsonMessage(message)
            DataFormat.XML -> encodeXmlMessage(message)
            DataFormat.TEXT -> message.toString()
            DataFormat.BINARY -> throw IllegalArgumentException("二进制格式不支持编码为字符串")
        }
    }
    
    /**
     * 编码消息为二进制数据
     * 
     * @param message 要编码的消息对象
     * @return 编码后的二进制数据
     */
    fun encodeMessageToBuffer(message: Any): Buffer {
        return when (config.dataFormat) {
            DataFormat.JSON -> Buffer.buffer(encodeJsonMessage(message).toByteArray(Charset.forName(config.charset)))
            DataFormat.XML -> Buffer.buffer(encodeXmlMessage(message).toByteArray(Charset.forName(config.charset)))
            DataFormat.TEXT -> Buffer.buffer(message.toString().toByteArray(Charset.forName(config.charset)))
            DataFormat.BINARY -> {
                if (message is Buffer) {
                    message
                } else {
                    throw IllegalArgumentException("不支持的二进制消息类型: ${message.javaClass.name}")
                }
            }
        }
    }
    
    /**
     * 将对象编码为JSON字符串
     * 
     * @param message 要编码的对象
     * @return JSON字符串
     */
    private fun encodeJsonMessage(message: Any): String {
        return try {
            objectMapper.writeValueAsString(message)
        } catch (e: Exception) {
            logger.error("编码JSON消息失败", e)
            "{\"error\":\"编码失败\"}"
        }
    }
    
    /**
     * 将对象编码为XML字符串
     * 
     * @param message 要编码的对象
     * @return XML字符串
     */
    private fun encodeXmlMessage(message: Any): String {
        // 简单实现，实际项目中可以使用JAXB或其他XML生成库
        return try {
            // 这里只是简单地返回对象的字符串表示
            // 实际应用中应该使用XML生成库将对象转换为XML
            message.toString()
        } catch (e: Exception) {
            logger.error("编码XML消息失败", e)
            "<error>编码失败</error>"
        }
    }
    
    /**
     * 添加消息监听器
     * 
     * @param listener 消息监听器
     */
    fun addMessageListener(listener: MessageListener) {
        messageListeners.add(listener)
    }
    
    /**
     * 移除消息监听器
     * 
     * @param listener 消息监听器
     * @return 移除成功返回true，否则返回false
     */
    fun removeMessageListener(listener: MessageListener): Boolean {
        return messageListeners.remove(listener)
    }
}

/**
 * 消息处理器配置类
 * 
 * @property dataFormat 数据格式
 * @property charset 字符集
 */
data class MessageProcessorConfig(
    val dataFormat: DataFormat = DataFormat.JSON,
    val charset: String = "UTF-8"
)

/**
 * 数据格式枚举
 */
enum class DataFormat {
    JSON,    // JSON格式
    XML,     // XML格式
    BINARY,  // 二进制格式
    TEXT     // 纯文本格式
}

/**
 * 消息监听器接口
 */
interface MessageListener {
    /**
     * 处理收到的消息
     * 
     * @param clientId 客户端ID
     * @param message 解析后的消息对象
     */
    fun onMessageReceived(clientId: String, message: Any)
}