package cn.iocoder.dfy.module.iot.spray.protocol.generic

import io.vertx.core.buffer.Buffer
import io.vertx.core.parsetools.RecordParser
import org.slf4j.LoggerFactory
import java.util.*

/**
 * 通用协议解码器
 * 
 * 用于解析通用协议格式的二进制数据
 * 
 * @author lwc
 * @date 2023-07-05
 */
class ProtocolDecoder {
    private val logger = LoggerFactory.getLogger(ProtocolDecoder::class.java)

    /**
     * 创建一个处理粘包/拆包问题的RecordParser
     *
     * @param handler 解析到完整消息后的处理函数
     * @return RecordParser实例
     */
    fun createParser(handler: (ProtocolMsg) -> Unit): RecordParser {
        // 创建一个局部变量来存储handler参数，避免在嵌套lambda中引用外部参数导致的问题
        val handlerLocal = handler

        // 创建主解析器
        val mainParser = RecordParser.newFixed(ProtocolHeader.HEADER_SIZE)

        // 设置主解析器的处理函数
        mainParser.handler { headerBuffer ->
            try {
                // 解析协议头
                val header = parseHeader(headerBuffer)

                // 如果协议头无效，重置解析器继续读取下一个协议头
                if (header == null) {
                    logger.warn("无效的协议头，重置解析器")
                    mainParser.setOutput(createParser(handlerLocal))
                    return@handler
                }

                // 读取消息体和包尾（数据长度 + 1字节包尾）
                val bodyLength = header.datalen.toInt()

                // 创建消息体解析器
                val bodyParser = RecordParser.newFixed(bodyLength + 1)

                // 设置消息体解析器的处理函数
                bodyParser.handler { bodyBuffer ->
                    try {
                        // 解析消息体和包尾
                        val message = parseBody(header, bodyBuffer)

                        // 如果消息有效，调用处理函数
                        if (message != null) {
                            handlerLocal(message)
                        }
                    } catch (e: Exception) {
                        logger.error("解析消息体时出错", e)
                    } finally {
                        // 重置解析器，继续读取下一个协议头
                        mainParser.setOutput(createParser(handlerLocal))
                    }
                }

                // 将主解析器的输出设置为消息体解析器
                mainParser.setOutput(bodyParser)
            } catch (e: Exception) {
                logger.error("解析协议头时出错", e)
                // 发生错误时，重置解析器
                mainParser.setOutput(createParser(handlerLocal))
            }
        }

        return mainParser
    }


    /**
     * 解析协议头
     * 
     * @param buffer 包含协议头数据的Buffer
     * @return 解析后的协议头，如果解析失败则返回null
     */
    private fun parseHeader(buffer: Buffer): ProtocolHeader? {
        try {
            val header = ProtocolHeader()
            
            // 读取包头标识
            buffer.getBytes(0, 2, header.packhead)
            
            // 验证包头标识
            if (header.packhead[0] != 0xFF.toByte() || header.packhead[1] != 0xFF.toByte()) {
                logger.warn("无效的包头标识: ${header.packhead.contentToString()}")
                return null
            }
            
            // 读取版本号
            buffer.getBytes(2, 4, header.version)
            
            // 验证版本号
            if (header.version[0] != 0x01.toByte() || header.version[1] != 0x01.toByte()) {
                logger.warn("不支持的版本号: ${header.version.contentToString()}")
                return null
            }
            
            // 读取目标地址和源地址
            header.des = buffer.getByte(4)
            header.src = buffer.getByte(5)
            
            // 读取IP地址
            buffer.getBytes(6, 10, header.ip)
            
            // 读取MAC地址
            buffer.getBytes(10, 16, header.mac)
            
            // 读取设备编码
            buffer.getBytes(16, 26, header.devcode)
            
            // 读取保留字段
            buffer.getBytes(26, 58, header.reserve)
            
            // 读取数据长度
            header.datalen = buffer.getShort(58)
            
            return header
        } catch (e: Exception) {
            logger.error("解析协议头时出错", e)
            return null
        }
    }
    
    /**
     * 解析消息体和包尾
     * 
     * @param header 已解析的协议头
     * @param buffer 包含消息体和包尾的Buffer
     * @return 完整的协议消息，如果解析失败则返回null
     */
    private fun parseBody(header: ProtocolHeader, buffer: Buffer): ProtocolMsg? {
        try {
            val bodyLength = header.datalen.toInt()
            
            // 创建消息对象
            val message = ProtocolMsg(header.datalen)
            message.protocolHeader = header
            
            // 读取消息体
            buffer.getBytes(0, bodyLength, message.body)
            
            // 读取包尾
            val packend = buffer.getByte(bodyLength)
            message.packend = packend
            
            // 验证包尾
            if (packend != 0xFA.toByte()) {
                logger.warn("无效的包尾标识: $packend")
                return null
            }
            
            return message
        } catch (e: Exception) {
            logger.error("解析消息体时出错", e)
            return null
        }
    }
    
    /**
     * 直接解析完整的二进制数据
     * 
     * @param data 完整的二进制数据
     * @return 解析后的协议消息，如果解析失败则返回null
     */
    fun decode(data: ByteArray): ProtocolMsg? {
        try {
            if (data.size < ProtocolHeader.HEADER_SIZE + 1) { // 至少包含协议头和包尾
                logger.warn("数据长度不足: ${data.size}")
                return null
            }
            
            // 解析协议头
            // 解析协议头
            val fullBuffer = Buffer.buffer(data)
            val headerBuffer = fullBuffer.getBuffer(0, ProtocolHeader.HEADER_SIZE)
            val header = parseHeader(headerBuffer)
            
            if (header == null) {
                return null
            }
            
            val bodyLength = header.datalen.toInt()
            
            // 验证数据长度
            if (data.size < ProtocolHeader.HEADER_SIZE + bodyLength + 1) {
                logger.warn("数据长度不足，期望: ${ProtocolHeader.HEADER_SIZE + bodyLength + 1}，实际: ${data.size}")
                return null
            }
            
            // 解析消息体和包尾
            val bodyBuffer = fullBuffer.getBuffer(ProtocolHeader.HEADER_SIZE, ProtocolHeader.HEADER_SIZE + bodyLength + 1)
            return parseBody(header, bodyBuffer)
        } catch (e: Exception) {
            logger.error("解析数据时出错", e)
            return null
        }
    }
}