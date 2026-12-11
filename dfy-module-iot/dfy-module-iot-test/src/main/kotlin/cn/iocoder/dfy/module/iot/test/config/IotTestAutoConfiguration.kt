package cn.iocoder.dfy.module.iot.test.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import

/**
 * IoT测试模块自动配置类
 * 
 * 自动配置IoT测试模块的组件和依赖
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Configuration
@ComponentScan(basePackages = ["cn.iocoder.dfy.module.iot.test"])
@EnableConfigurationProperties(IotTestProperties::class)
@Import(VertxConfig::class)
class IotTestAutoConfiguration