package cn.iocoder.dfy.module.iot.spray.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

/**
 * 喷雾设备模块配置
 * 
 * 包含网络扫描、TCP服务器和协议处理的配置参数
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Configuration
@ConfigurationProperties(prefix = "spray")
class SprayConfig {
    /** 网络扫描配置 */
    val network = NetworkConfig()
    
    /** TCP服务器配置 */
    val server = ServerConfig()
    
    /** 协议处理配置 */
    val protocol = ProtocolConfig()
    
    /**
     * 网络扫描配置
     */
    class NetworkConfig {
        /** 默认扫描超时时间（毫秒） */
        var scanTimeoutMs: Long = 5000
        
        /** 默认扫描端口 */
        var defaultPort: Int = 8080
        
        /** 默认扫描网段 */
        var defaultCidr: String = "192.168.1.0/24"
        
        /** 最大并发扫描数 */
        var maxConcurrentScans: Int = 100
    }
    
    /**
     * TCP服务器配置
     */
    class ServerConfig {
        /** 服务器监听端口 */
        var port: Int = 9876
        
        /** 服务器监听地址 */
        var host: String = "0.0.0.0"
        
        /** 最大连接数 */
        var maxConnections: Int = 1000
        
        /** 空闲超时时间（秒） */
        var idleTimeoutSeconds: Int = 300
        
        /** 是否启用SSL/TLS */
        var ssl: Boolean = false
        
        /** SSL证书路径 */
        var certPath: String = ""
        
        /** SSL密钥路径 */
        var keyPath: String = ""
    }
    
    /**
     * 协议处理配置
     */
    class ProtocolConfig {
        /** 最大消息大小（字节） */
        var maxMessageSize: Int = 65536
        
        /** 是否启用日志记录 */
        var enableLogging: Boolean = true
        
        /** 是否启用消息验证 */
        var validateMessages: Boolean = true
        
        /** 支持的协议类型 */
        var supportedProtocols: List<String> = listOf("SPRAY", "GENERIC")
    }
}