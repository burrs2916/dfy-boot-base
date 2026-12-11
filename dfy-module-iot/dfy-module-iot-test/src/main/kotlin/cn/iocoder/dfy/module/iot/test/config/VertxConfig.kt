package cn.iocoder.dfy.module.iot.test.config

import io.vertx.core.Vertx
import io.vertx.core.VertxOptions
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.annotation.PreDestroy

/**
 * Vertx配置类
 * 
 * 配置和管理Vertx实例
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Configuration
class VertxConfig {
    private val logger = LoggerFactory.getLogger(VertxConfig::class.java)
    
    private var vertx: Vertx? = null
    
    /**
     * 创建Vertx实例
     * 
     * @return Vertx实例
     */
    @Bean
    fun vertx(): Vertx {
        logger.info("创建Vertx实例")
        
        val options = VertxOptions()
            .setEventLoopPoolSize(Runtime.getRuntime().availableProcessors() * 2)
            .setWorkerPoolSize(50)
            .setInternalBlockingPoolSize(50)
        
        vertx = Vertx.vertx(options)
        return vertx!!
    }
    
    /**
     * 销毁Vertx实例
     */
    @PreDestroy
    fun destroyVertx() {
        logger.info("销毁Vertx实例")
        vertx?.close()
    }
}