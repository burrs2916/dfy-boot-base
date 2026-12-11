package cn.iocoder.dfy.module.report.framework.jmreport.config;

import cn.iocoder.dfy.framework.security.config.SecurityProperties;
import cn.iocoder.dfy.module.system.api.oauth2.OAuth2TokenApi;
import cn.iocoder.dfy.module.system.api.permission.PermissionApi;
import cn.iocoder.dfy.module.report.framework.jmreport.core.service.JimuDragExternalServiceImpl
import cn.iocoder.dfy.module.report.framework.jmreport.core.service.JmReportTokenServiceImpl;
import org.jeecg.modules.jmreport.api.JmReportTokenServiceI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 积木报表（JimuReport）的集成配置类
 * <p>
 * 该类负责将积木报表框架与当前系统进行整合，包括组件扫描、核心服务注册、
 * 安全认证对接等配置，确保报表功能能够正常集成到系统中并遵循系统的安全规范。
 *
 * @author 芋道源码
 */
@Configuration(proxyBeanMethods = false)
// 标记为Spring配置类，用于定义Bean和配置逻辑；proxyBeanMethods=false表示不生成代理类，提升性能（适用于纯Bean注册场景）
@ComponentScan(basePackages = ["org.jeecg.modules.jmreport"])
// 扫描积木报表的核心包，确保其内部组件（如控制器、服务、工具类等）能被Spring自动发现并注册为Bean
class JmReportConfiguration : WebMvcConfigurer {

    /**
     * 注册积木报表的令牌服务实现类，用于报表访问的身份认证与权限校验
     * <p>
     * 该Bean是系统与积木报表安全体系对接的核心，通过整合系统的OAuth2令牌服务、
     * 权限服务和安全配置，实现报表访问的统一认证和授权。
     *
     * @param oAuth2TokenApi 系统的OAuth2令牌API，提供令牌创建、校验、刷新等功能
     * @param permissionApi 系统的权限API，提供用户权限校验、角色判断等功能
     * @param securityProperties 系统安全配置属性（如令牌有效期、加密策略等）
     * @return 实现了JmReportTokenServiceI接口的自定义报表令牌服务实例
     */
    @Bean
    fun jmReportTokenService(
        oAuth2TokenApi: OAuth2TokenApi,
        permissionApi: PermissionApi,
        securityProperties: SecurityProperties
    ): JmReportTokenServiceI {
        // 创建自定义的报表令牌服务实例，传入系统的核心服务和配置，实现报表认证与系统安全的对接
        return JmReportTokenServiceImpl(oAuth2TokenApi, permissionApi, securityProperties)
    }

    /**
     * 注册积木报表拖拽功能的扩展服务（可选）
     * <p>
     * 该Bean用于自定义报表设计器的拖拽交互逻辑，如数据源过滤、字段权限控制、
     * 自定义组件渲染等。默认注释，需根据业务需求实现后启用。
     *
     * @return 积木报表拖拽功能的扩展服务实例
     */
    @Bean // 暂时注释：实际业务中需自定义扩展逻辑后取消注释
    @Primary
    // 当存在多个同类型Bean时，该实例优先被注入，确保使用自定义的扩展实现
    fun jmOnlDragExternalService(): JimuDragExternalServiceImpl {
        return JimuDragExternalServiceImpl() // 返回默认实现，实际使用时需重写扩展方法
    }

}