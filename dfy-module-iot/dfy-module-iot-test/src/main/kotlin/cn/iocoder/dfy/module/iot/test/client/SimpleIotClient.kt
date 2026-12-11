package cn.iocoder.dfy.module.iot.test.client

import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetClientOptions
import io.vertx.kotlin.coroutines.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import java.nio.ByteOrder
import java.nio.charset.Charset
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

/**
 * 简单IoT客户端
 * 
 * 提供简单的TCP客户端功能，用于测试IoT服务器
 * 
 * @author lwc
 * @date 2023-07-05
 */
class SimpleIotClient(
    private val vertx: Vertx,
    private val host: String,
    private val port: Int,
    private val options: ClientOptions = ClientOptions()
) {
    private val logger = LoggerFactory.getLogger(SimpleIotClient::class.java)
    
    /**
     * 发送消息并等待响应
     * 
     * @param message 要发送的消息
     * @param timeout 超时时间(毫秒)
     * @return 服务器响应
     */
    suspend fun sendAndReceive(message: String, timeout: Long = 5000): String = withContext(Dispatchers.IO) {
        val clientOptions = NetClientOptions()
            .setConnectTimeout(timeout.toInt())
            .setReconnectAttempts(0)
        
        val client = vertx.createNetClient(clientOptions)
        
        try {
            val socket = client.connect(port, host).await()
            
            // 创建一个CompletableFuture来接收响应
            val responseFuture = CompletableFuture<String>()
            
            // 设置消息处理器
            socket.handler { buffer ->
                val response = decodeMessage(buffer)
                logger.debug("收到服务器响应: $response")
                responseFuture.complete(response)
            }
            
            // 设置异常处理器
            socket.exceptionHandler { e ->
                logger.error("连接异常", e)
                responseFuture.completeExceptionally(e)
            }
            
            // 设置关闭处理器
            socket.closeHandler {
                if (!responseFuture.isDone) {
                    responseFuture.complete("")
                }
            }
            
            // 编码并发送消息
            val buffer = encodeMessage(message)
            socket.write(buffer)
            
            // 等待响应或超时
            try {
                val response = withTimeout(timeout) {
                    responseFuture.get()
                }
                
                // 关闭连接
                socket.close()
                
                return@withContext response
            } catch (e: Exception) {
                logger.error("等待响应超时", e)
                socket.close()
                throw e
            }
        } finally {
            client.close()
        }
    }
    
    /**
     * 编码消息
     * 
     * @param message 要编码的消息
     * @return 编码后的Buffer
     */
    private fun encodeMessage(message: String): Buffer {
        val messageBytes = message.toByteArray(Charset.forName(options.charset))
        
        return when (options.messageFormat) {
            MessageFormat.LENGTH_FIELD -> {
                val length = messageBytes.size
                
                // 创建包含长度前缀的Buffer
                val buffer = Buffer.buffer(options.lengthFieldLength + length)
                
                // 写入长度字段
                when (options.lengthFieldLength) {
                    1 -> buffer.appendByte(length.toByte())
                    2 -> {
                        if (options.byteOrder == ByteOrder.BIG_ENDIAN) {
                            buffer.appendShort(length.toShort())
                        } else {
                            buffer.appendShortLE(length.toShort())
                        }
                    }
                    4 -> {
                        if (options.byteOrder == ByteOrder.BIG_ENDIAN) {
                            buffer.appendInt(length)
                        } else {
                            buffer.appendIntLE(length)
                        }
                    }
                    else -> throw IllegalArgumentException("不支持的长度字段长度: ${options.lengthFieldLength}")
                }
                
                // 写入消息内容
                buffer.appendBytes(messageBytes)
                buffer
            }
            MessageFormat.DELIMITER -> {
                val buffer = Buffer.buffer(messageBytes)
                buffer.appendString(options.delimiter)
                buffer
            }
            MessageFormat.FIXED_LENGTH -> {
                // 创建固定长度的Buffer
                val buffer = Buffer.buffer(options.fixedMessageLength)
                
                // 写入消息内容
                buffer.appendBytes(messageBytes)
                
                // 如果消息长度不足，填充空字节
                if (messageBytes.size < options.fixedMessageLength) {
                    val padding = ByteArray(options.fixedMessageLength - messageBytes.size)
                    buffer.appendBytes(padding)
                }
                
                buffer
            }
            MessageFormat.RAW -> {
                Buffer.buffer(messageBytes)
            }
        }
    }
    
    /**
     * 解码消息
     * 
     * @param buffer 要解码的Buffer
     * @return 解码后的字符串
     */
    private fun decodeMessage(buffer: Buffer): String {
        return buffer.toString(Charset.forName(options.charset))
    }
    
    /**
     * 带超时的操作
     * 
     * @param timeout 超时时间(毫秒)
     * @param block 要执行的操作
     * @return 操作结果
     */
    private suspend fun <T> withTimeout(timeout: Long, block: suspend () -> T): T = withContext(Dispatchers.IO) {
        val future = CompletableFuture<T>()
        
        // 创建一个定时器，在超时后完成future
        val timerId = vertx.setTimer(timeout) {
            if (!future.isDone) {
                future.completeExceptionally(Exception("操作超时"))
            }
        }
        
        try {
            // 执行操作
            val result = block()
            
            // 取消定时器
            vertx.cancelTimer(timerId)
            
            // 完成future
            if (!future.isDone) {
                future.complete(result)
            }
            
            result
        } catch (e: Exception) {
            // 取消定时器
            vertx.cancelTimer(timerId)
            
            // 完成future
            if (!future.isDone) {
                future.completeExceptionally(e)
            }
            
            throw e
        }
    }
    
    /**
     * 客户端选项类
     * 
     * @property messageFormat 消息格式
     * @property charset 字符集
     * @property lengthFieldLength 长度字段长度(字节)
     * @property byteOrder 字节序
     * @property delimiter 分隔符
     * @property fixedMessageLength 固定消息长度(字节)
     */
    data class ClientOptions(
        val messageFormat: MessageFormat = MessageFormat.RAW,
        val charset: String = "UTF-8",
        val lengthFieldLength: Int = 4,
        val byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN,
        val delimiter: String = "\r\n",
        val fixedMessageLength: Int = 1024
    )
    
    /**
     * 消息格式枚举
     */
    enum class MessageFormat {
        LENGTH_FIELD,  // 长度字段前缀
        DELIMITER,     // 分隔符
        FIXED_LENGTH,  // 固定长度
        RAW            // 原始数据
    }
}