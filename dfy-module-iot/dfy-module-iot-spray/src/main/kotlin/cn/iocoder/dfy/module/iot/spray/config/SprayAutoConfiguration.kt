package cn.iocoder.dfy.module.iot.spray.config

import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayProtocolHandler
import cn.iocoder.dfy.module.iot.spray.protocol.generic.LoggingDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolEncoder
import cn.iocoder.dfy.module.iot.spray.utils.HexUtils
import cn.iocoder.dfy.module.iot.spray.utils.NetworkUtils
import io.vertx.core.Vertx
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * 喷雾设备模块自动配置
 * 
 * 提供喷雾设备模块所需的各种Bean，实现自动配置
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Configuration
@EnableConfigurationProperties(SprayConfig::class)
class SprayAutoConfiguration {
    
    private val logger = LoggerFactory.getLogger(SprayAutoConfiguration::class.java)
    
    /**
     * 配置Vertx实例
     * 
     * @return Vertx实例
     */
    @Bean
    @ConditionalOnMissingBean
    fun vertx(): Vertx {
        logger.info("创建Vertx实例")
        return Vertx.vertx()
    }
    
    /**
     * 配置网络工具类
     * 
     * @param vertx Vertx实例
     * @param config 配置参数
     * @return NetworkUtils实例
     */
    @Bean
    @ConditionalOnMissingBean
    fun networkUtils(vertx: Vertx, config: SprayConfig): NetworkUtils {
        logger.info("创建NetworkUtils实例，扫描超时: {}ms", config.network.scanTimeoutMs)
        return NetworkUtils(vertx, config.network.scanTimeoutMs)
    }
    
    /**
     * 配置喷雾协议处理器
     * 
     * @return SprayProtocolHandler实例
     */
    @Bean
    @ConditionalOnMissingBean
    fun sprayProtocolHandler(): SprayProtocolHandler {
        logger.info("创建SprayProtocolHandler实例")
        return SprayProtocolHandler()
    }
    
    /**
     * 配置通用协议编码器
     * 
     * @return ProtocolEncoder实例
     */
    @Bean
    @ConditionalOnMissingBean
    fun protocolEncoder(): ProtocolEncoder {
        logger.info("创建ProtocolEncoder实例")
        return ProtocolEncoder()
    }
    
    /**
     * 配置通用协议解码器
     * 
     * @return ProtocolDecoder实例
     */
    @Bean
    @ConditionalOnMissingBean
    fun protocolDecoder(): ProtocolDecoder {
        logger.info("创建ProtocolDecoder实例")
        return ProtocolDecoder()
    }
    
    /**
     * 配置日志记录解码器
     * 
     * @param config 配置参数
     * @return LoggingDecoder实例
     */
    @Bean
    @ConditionalOnMissingBean
    fun loggingDecoder(config: SprayConfig): LoggingDecoder {
        logger.info("创建LoggingDecoder实例，启用日志: {}", config.protocol.enableLogging)
        return LoggingDecoder()
    }
    
    /**
     * 配置十六进制工具类
     * 
     * @return HexUtils实例
     */
    @Bean
    @ConditionalOnMissingBean
    fun hexUtils(): HexUtils {
        logger.info("创建HexUtils实例")
        return HexUtils()
    }
}