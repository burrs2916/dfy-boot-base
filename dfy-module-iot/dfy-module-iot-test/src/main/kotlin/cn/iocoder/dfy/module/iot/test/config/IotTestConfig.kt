package cn.iocoder.dfy.module.iot.test.config

import cn.iocoder.dfy.module.iot.test.processor.DataFormat
import cn.iocoder.dfy.module.iot.test.processor.MessageProcessorConfig
import cn.iocoder.dfy.module.iot.test.server.MessageFormat
import cn.iocoder.dfy.module.iot.test.server.TcpServerConfig
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.ConstructorBinding
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.nio.ByteOrder

/**
 * IoT测试模块配置类
 * 
 * 从application.yml加载配置信息
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Configuration
class IotTestConfig {
    
    /**
     * 创建TCP服务器配置Bean
     * 
     * @param properties 配置属性
     * @return TCP服务器配置
     */
    @Bean
    fun tcpServerConfig(properties: IotTestProperties): TcpServerConfig {
        val tcpProps = properties.tcp.server
        
        // 解析消息格式
        val messageFormat = when (tcpProps.messageFormat.lowercase()) {
            "length_field" -> MessageFormat.LENGTH_FIELD
            "delimiter" -> MessageFormat.DELIMITER
            "fixed_length" -> MessageFormat.FIXED_LENGTH
            "raw" -> MessageFormat.RAW
            else -> MessageFormat.LENGTH_FIELD
        }
        
        // 解析字节序
        val byteOrder = when (tcpProps.byteOrder.lowercase()) {
            "big_endian" -> ByteOrder.BIG_ENDIAN
            "little_endian" -> ByteOrder.LITTLE_ENDIAN
            else -> ByteOrder.BIG_ENDIAN
        }
        
        // 解析分隔符
        val delimiter = tcpProps.delimiter.toByteArray(Charsets.UTF_8)
        
        return TcpServerConfig(
            port = tcpProps.port,
            host = tcpProps.host,
            idleTimeout = tcpProps.idleTimeout,
            bufferSize = tcpProps.bufferSize,
            maxMessageSize = tcpProps.maxMessageSize,
            messageFormat = messageFormat,
            charset = tcpProps.charset,
            lengthFieldLength = tcpProps.lengthFieldLength,
            byteOrder = byteOrder,
            delimiter = delimiter,
            fixedMessageLength = tcpProps.fixedMessageLength
        )
    }
    
    /**
     * 创建消息处理器配置Bean
     * 
     * @param properties 配置属性
     * @return 消息处理器配置
     */
    @Bean
    fun messageProcessorConfig(properties: IotTestProperties): MessageProcessorConfig {
        val dataProps = properties.data.processing
        
        // 解析数据格式
        val dataFormat = when (dataProps.format.uppercase()) {
            "JSON" -> DataFormat.JSON
            "XML" -> DataFormat.XML
            "BINARY" -> DataFormat.BINARY
            "TEXT" -> DataFormat.TEXT
            else -> DataFormat.JSON
        }
        
        return MessageProcessorConfig(
            dataFormat = dataFormat,
            charset = dataProps.charset
        )
    }
}

/**
 * IoT测试模块配置属性
 * 
 * @property network 网络扫描配置
 * @property tcp TCP服务器配置
 * @property data 数据处理配置
 */
@ConstructorBinding
@ConfigurationProperties(prefix = "")
data class IotTestProperties(
    val network: NetworkProperties = NetworkProperties(),
    val tcp: TcpProperties = TcpProperties(),
    val data: DataProperties = DataProperties()
)

/**
 * 网络扫描配置属性
 * 
 * @property scan 扫描配置
 */
data class NetworkProperties(
    val scan: ScanProperties = ScanProperties()
)

/**
 * 扫描配置属性
 * 
 * @property cidr 扫描网段(CIDR格式)
 * @property ports 扫描端口列表
 * @property timeout 连接超时时间(毫秒)
 * @property threads 扫描线程数
 * @property retry 重试次数
 */
data class ScanProperties(
    val cidr: String = "192.168.1.0/24",
    val ports: String = "1883,8883,502,1502,22,23,80,443,8080,8443",
    val timeout: Int = 3000,
    val threads: Int = 10,
    val retry: Int = 2
)

/**
 * TCP配置属性
 * 
 * @property server 服务器配置
 */
data class TcpProperties(
    val server: ServerProperties = ServerProperties()
)

/**
 * 服务器配置属性
 * 
 * @property port 服务器端口
 * @property host 服务器主机
 * @property idleTimeout 空闲超时时间(秒)
 * @property bufferSize 缓冲区大小(字节)
 * @property maxMessageSize 最大消息大小(字节)
 * @property messageFormat 消息格式
 * @property charset 字符集
 * @property lengthFieldLength 长度字段长度(字节)
 * @property byteOrder 字节序
 * @property delimiter 分隔符
 * @property fixedMessageLength 固定消息长度(字节)
 */
data class ServerProperties(
    val port: Int = 9000,
    val host: String = "0.0.0.0",
    val idleTimeout: Int = 300,
    val bufferSize: Int = 4096,
    val maxMessageSize: Int = 1048576, // 1MB
    val messageFormat: String = "length_field",
    val charset: String = "UTF-8",
    val lengthFieldLength: Int = 4,
    val byteOrder: String = "big_endian",
    val delimiter: String = "\r\n",
    val fixedMessageLength: Int = 1024
)

/**
 * 数据处理配置属性
 * 
 * @property processing 处理配置
 */
data class DataProperties(
    val processing: ProcessingProperties = ProcessingProperties()
)

/**
 * 处理配置属性
 * 
 * @property format 数据格式
 * @property charset 字符集
 * @property maxMessageSize 最大消息大小(字节)
 */
data class ProcessingProperties(
    val format: String = "JSON",
    val charset: String = "UTF-8",
    val maxMessageSize: Int = 1048576 // 1MB
)