package cn.iocoder.dfy.module.report.framework.jmreport.config

import cn.iocoder.dfy.framework.security.config.AuthorizeRequestsCustomizer
import cn.iocoder.dfy.module.system.api.oauth2.OAuth2TokenApi
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer
import org.springframework.security.web.firewall.StrictHttpFirewall
import javax.annotation.Resource

/**
 * 报表模块（积木报表）的Security安全配置类
 * 解决"Cannot create an instance of an abstract class"错误：显式实现接口而非依赖lambda隐式转换
 */
@Configuration("reportSecurityConfiguration")
class SecurityConfiguration {

    /**
     * OAuth2令牌API，预留用于自定义认证逻辑扩展
     */
    @Resource
    private lateinit var oauth2TokenApi: OAuth2TokenApi

    @Bean("reportAuthorizeRequestsCustomizer")
    fun authorizeRequestsCustomizer(): AuthorizeRequestsCustomizer {
        return object : AuthorizeRequestsCustomizer() {
            override fun customize(registry: AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry) {

                // 1. 静态资源匹配规则
                registry.requestMatchers(
                    // 积木报表静态资源
                    "/jmreport/*/*.js",
                    "/jmreport/*/*.css",
                    "/jmreport/*/*.ico",
                    "/jmreport/*/*.png",
                    "/jmreport/*/*.jpg",
                    "/jmreport/*/*.jpeg",
                    "/jmreport/*/*.gif",
                    "/jmreport/*/*.svg",
                    "/jmreport/*/*.woff",
                    "/jmreport/*/*.woff2",
                    "/jmreport/*/*.ttf",

                    // 仪表盘静态资源（原有规则保留，作为补充）
                    "/drag/*/*.js",
                    "/drag/*/*.css",
                    "/drag/*/*.ico",
                    "/drag/*/*.png",
                    "/drag/*/*.jpg",
                    "/drag/*/*.jpeg",
                    "/drag/*/*.gif",
                    "/drag/*/*.svg",
                    "/drag/*/*.woff",
                    "/drag/*/*.woff2",
                    "/drag/*/*.ttf"
                ).permitAll()

                // 2. 核心业务接口必须认证（原有规则不变）
                registry.requestMatchers("/jmreport/view/**").authenticated()
                registry.requestMatchers("/drag/page/edit").authenticated()

                // 3. 其他相关路径默认需认证（原有规则不变）
                registry.requestMatchers("/jmreport/**").authenticated()
                registry.requestMatchers("/drag/**").authenticated()
                registry.requestMatchers("/jimubi/**").authenticated()
            }
        }
    }
    /**
     * 自定义HTTP防火墙配置
     * 支持静态资源访问中的特殊路径格式
     */
    @Bean
    fun webSecurityCustomizer(): WebSecurityCustomizer {
        val firewall = StrictHttpFirewall()
        firewall.setAllowBackSlash(true)                // 允许反斜杠
        firewall.setAllowUrlEncodedDoubleSlash(true)    // 允许编码的双斜杠
        firewall.setAllowUrlEncodedPercent(true)        // 允许百分号编码
        return WebSecurityCustomizer { web -> web.httpFirewall(firewall) }
    }
}
