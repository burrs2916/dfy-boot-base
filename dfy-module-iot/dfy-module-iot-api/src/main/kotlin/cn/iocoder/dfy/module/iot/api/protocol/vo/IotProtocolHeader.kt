package net.chenlin.dp.modules.network.netty.vo

/**
 * 协议头定义类
 * 
 * 该类定义了通信协议的头部结构，包含了各种必要的协议字段
 * 用于网络通信中的数据包封装和解析
 * 
 * @author lwc
 * @date 2023-07-05
 */
class IotProtocolHeader {
    // 包头标识，固定为 0xFF 0xFF
    var packhead: ByteArray
    // 协议版本号
    var version: ByteArray
    // 目标地址
    var des: Byte = 0
    // 源地址
    var src: Byte = 0
    // IP地址（4字节）
    var ip: ByteArray
    // MAC地址（6字节）
    var mac: ByteArray
    // 设备编码（10字节）
    var devcode: ByteArray
    // 保留字段（32字节）
    var reserve: ByteArray
    // 数据长度
    var datalen: Short = 0

    /**
     * 构造函数
     * 初始化协议头的各个字段为默认值
     */
    init {
        // 初始化包头为 0xFF 0xFF
        packhead = ByteArray(2)
        packhead[0] = -1  // 0xFF
        packhead[1] = -1  // 0xFF

        // 初始化版本号为 1.1
        version = ByteArray(2)
        version[0] = 1
        version[1] = 1

        // 初始化目标地址为 18，源地址为 2
        des = 18
        src = 2

        // 初始化其他字段的大小
        ip = ByteArray(4)      // IPv4地址（4字节）
        mac = ByteArray(6)     // MAC地址（6字节）
        devcode = ByteArray(10) // 设备编码（10字节）
        reserve = ByteArray(32) // 保留字段（32字节）
    }
}

/* 
 * 原始文件位置：C:\Users\Administrator\Desktop\喷雾部署\sprayv2\sprayv2.jar!\BOOT-INF\classes\net\chenlin\dp\modules\network\netty\vo\ProtocolHeader.class
 * Java编译器版本：8 (52.0)
 * JD-Core版本：1.1.3
 */