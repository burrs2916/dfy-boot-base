package cn.iocoder.dfy.module.iot.spray.protocol.generic

/**
 * 通用协议消息
 * 
 * 包含协议头、消息体和包尾标识
 * 
 * @author lwc
 * @date 2023-07-05
 */
class ProtocolMsg(dataLength: Short = 0) {
    /** 协议头 */
    var protocolHeader: ProtocolHeader = ProtocolHeader()
    
    /** 消息体 */
    var body: ByteArray = ByteArray(dataLength.toInt())
    
    /** 包尾标识，默认为 0xFA */
    var packend: Byte = 0xFA.toByte()
    
    /**
     * 获取消息的总长度（协议头 + 消息体 + 包尾）
     * 
     * @return 消息总长度
     */
    fun getTotalLength(): Int {
        return ProtocolHeader.HEADER_SIZE + body.size + 1
    }
    
    /**
     * 获取命令码（通常是消息体的前两个字节）
     * 
     * @return 命令码，如果消息体长度不足则返回0
     */
    fun getCmd(): Int {
        if (body.size < 2) return 0
        return ((body[0].toInt() and 0xFF) shl 8) or (body[1].toInt() and 0xFF)
    }
}