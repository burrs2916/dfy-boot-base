package cn.iocoder.dfy.module.iot.config;

import io.vertx.core.Vertx;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Vertx配置类
 * 提供Vertx实例的Bean定义
 */
@Configuration
public class VertxConfig {

    /**
     * 创建并配置Vertx实例
     * @return Vertx实例
     */
    @Bean
    public Vertx vertx() {
        // 创建默认的Vertx实例
        return Vertx.vertx();
    }

}