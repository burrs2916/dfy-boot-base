package cn.iocoder.dfy.module.iot.spray.protocol.generic

import io.vertx.core.buffer.Buffer
import org.slf4j.LoggerFactory

/**
 * 通用协议编码器
 * 
 * 用于将协议消息对象编码为二进制数据
 * 
 * @author lwc
 * @date 2023-07-05
 */
class ProtocolEncoder {
    private val logger = LoggerFactory.getLogger(ProtocolEncoder::class.java)
    
    /**
     * 编码协议消息
     * 
     * @param msg 待编码的协议消息
     * @return 编码后的二进制数据，如果编码失败则返回null
     */
    fun encode(msg: ProtocolMsg): ByteArray? {
        try {
            // 验证消息
            if (msg.protocolHeader == null) {
                logger.error("协议头为空")
                return null
            }
            
            // 更新数据长度
            msg.protocolHeader.datalen = msg.body.size.toShort()
            
            // 创建缓冲区
            val buffer = Buffer.buffer(msg.getTotalLength())
            
            // 写入协议头
            buffer.appendBytes(msg.protocolHeader.packhead)
            buffer.appendBytes(msg.protocolHeader.version)
            buffer.appendByte(msg.protocolHeader.des)
            buffer.appendByte(msg.protocolHeader.src)
            buffer.appendBytes(msg.protocolHeader.ip)
            buffer.appendBytes(msg.protocolHeader.mac)
            buffer.appendBytes(msg.protocolHeader.devcode)
            buffer.appendBytes(msg.protocolHeader.reserve)
            buffer.appendShort(msg.protocolHeader.datalen)
            
            // 写入消息体
            buffer.appendBytes(msg.body)
            
            // 写入包尾
            buffer.appendByte(msg.packend)
            
            return buffer.bytes
        } catch (e: Exception) {
            logger.error("编码消息时出错", e)
            return null
        }
    }
    
    /**
     * 创建一个新的协议消息
     * 
     * @param body 消息体
     * @param ip 可选的IP地址
     * @param mac 可选的MAC地址
     * @param devcode 可选的设备编码
     * @return 创建的协议消息
     */
    fun createMessage(body: ByteArray, ip: ByteArray? = null, mac: ByteArray? = null, devcode: ByteArray? = null): ProtocolMsg {
        val msg = ProtocolMsg(body.size.toShort())
        msg.body = body
        
        // 设置可选字段
        ip?.let { 
            if (it.size == 4) msg.protocolHeader.ip = it 
            else logger.warn("IP地址长度不正确: ${it.size}")
        }
        
        mac?.let { 
            if (it.size == 6) msg.protocolHeader.mac = it 
            else logger.warn("MAC地址长度不正确: ${it.size}")
        }
        
        devcode?.let { 
            if (it.size <= 10) {
                System.arraycopy(it, 0, msg.protocolHeader.devcode, 0, it.size)
            } else {
                logger.warn("设备编码长度超出限制: ${it.size}")
                System.arraycopy(it, 0, msg.protocolHeader.devcode, 0, 10)
            }
        }
        
        return msg
    }

    /**
     * 编码原始字节数组
     *
     * @param data 原始字节数组
     * @return 编码后的字节数组
     */
    fun encode(data: ByteArray): ByteArray {
        return data
    }
}