package cn.iocoder.dfy.module.iot.spray.protocol.generic

import io.vertx.core.Handler
import io.vertx.core.buffer.Buffer
import org.slf4j.LoggerFactory

/**
 * 日志记录解码器
 * 
 * 该解码器不改变消息内容，仅将接收到的二进制数据转换为十六进制字符串并记录日志
 * 可用于调试和监控网络通信
 * 
 * @author lwc
 * @date 2023-07-05
 */
class LoggingDecoder {
    /** 普通日志记录器 */
    private val logger = LoggerFactory.getLogger(LoggingDecoder::class.java)
    
    /** 网络通信日志记录器 */
    private val networkLogger = LoggerFactory.getLogger("network")
    
    /**
     * 创建一个日志处理器
     * 
     * @param nextHandler 下一个处理器，用于传递原始数据
     * @return 处理Buffer的Handler
     */
    fun createHandler(nextHandler: Handler<Buffer>): Handler<Buffer> {
        return Handler { buffer ->
            try {
                // 获取远程地址（如果可用）
                val remoteAddress = "unknown"
                
                // 将Buffer转换为十六进制字符串
                val hexString = bufferToHexString(buffer)
                
                // 记录日志
                networkLogger.info("接收数据 [from={}]: {}", remoteAddress, hexString)
                
                // 创建新的Buffer并复制原始数据
                val newBuffer = Buffer.buffer()
                for (i in 0 until buffer.length()) {
                    newBuffer.appendByte(buffer.getByte(i))
                }
                
                // 传递给下一个处理器
                nextHandler.handle(newBuffer)
            } catch (e: Exception) {
                logger.error("处理数据时出错", e)
                // 即使出错也尝试传递原始数据
                nextHandler.handle(buffer)
            }
        }
    }
    
    /**
     * 将Buffer转换为十六进制字符串
     * 
     * @param buffer 输入Buffer
     * @return 十六进制字符串表示
     */
    fun bufferToHexString(buffer: Buffer): String {
        val bytes = ByteArray(buffer.length())
        buffer.getBytes(0, buffer.length(), bytes)
        return bytesToHexString(bytes)
    }
    
    /**
     * 将字节数组转换为十六进制字符串
     * 
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    fun bytesToHexString(bytes: ByteArray): String {
        val hexChars = "0123456789ABCDEF".toCharArray()
        val result = StringBuilder(bytes.size * 3) // 每个字节需要2个字符 + 1个空格
        
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            result.append(hexChars[v ushr 4])
            result.append(hexChars[v and 0x0F])
            result.append(' ')
        }
        
        return result.toString().trim()
    }
}