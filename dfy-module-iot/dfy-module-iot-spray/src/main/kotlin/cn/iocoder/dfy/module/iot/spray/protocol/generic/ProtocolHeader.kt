package cn.iocoder.dfy.module.iot.spray.protocol.generic

/**
 * 通用协议头
 * 
 * 定义了通信协议的头部结构，包含包头标识、版本号、目标地址、源地址等字段
 * 
 * @author lwc
 * @date 2023-07-05
 */
class ProtocolHeader {
    /** 包头标识，固定为 [0xFF, 0xFF] */
    var packhead: ByteArray = ByteArray(2)
    
    /** 版本号，默认为 [0x01, 0x01] */
    var version: ByteArray = ByteArray(2)
    
    /** 目标地址 */
    var des: Byte = 0
    
    /** 源地址 */
    var src: Byte = 0
    
    /** IP地址，4字节 */
    var ip: ByteArray = ByteArray(4)
    
    /** MAC地址，6字节 */
    var mac: ByteArray = ByteArray(6)
    
    /** 设备编码，10字节 */
    var devcode: ByteArray = ByteArray(10)
    
    /** 保留字段，32字节 */
    var reserve: ByteArray = ByteArray(32)
    
    /** 数据长度 */
    var datalen: Short = 0

    /**
     * 构造函数，初始化默认值
     */
    init {
        // 设置默认包头 0xFF 0xFF
        packhead[0] = 0xFF.toByte()
        packhead[1] = 0xFF.toByte()
        
        // 设置默认版本号 0x01 0x01
        version[0] = 0x01
        version[1] = 0x01
        
        // 设置默认目标地址和源地址
        des = 18
        src = 2
    }
    
    companion object {
        /** 协议头大小：60字节 */
        const val HEADER_SIZE = 60
    }
}