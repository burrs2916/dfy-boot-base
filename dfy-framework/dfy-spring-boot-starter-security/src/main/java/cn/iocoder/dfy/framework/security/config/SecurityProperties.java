package cn.iocoder.dfy.framework.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;

/**
 * 系统安全配置属性类
 * <p>
 * 该类用于封装系统安全相关的配置项，通过读取 application.yml/application.properties 中的配置，
 * 统一管理令牌传递方式、Mock模式开关、免认证URL等安全参数，是系统安全框架的核心配置载体。
 *
 * @author 鼎飞益智源码
 */
@ConfigurationProperties(prefix = "dfy.security")
// 标记为配置属性类，指定配置前缀为 "dfy.security"，即配置文件中以该前缀开头的属性会映射到此类字段
@Validated
// 开启参数校验，结合 javax.validation 注解确保配置值的合法性
@Data
// Lombok 注解，自动生成 getter、setter、toString 等方法，简化代码
public class SecurityProperties {

    /**
     * HTTP 请求中携带访问令牌的请求头名称
     * <p>
     * 用于指定前端传递访问令牌（如 JWT）时使用的 HTTP Header 名称，符合 OAuth2.0 等认证框架的惯例。
     * 例如：若配置为 "Authorization"，前端需在请求头中携带 "Authorization: Bearer <token>"。
     */
    @NotEmpty(message = "Token Header 不能为空")
    // 校验注解：确保配置值不为 null 且不为空字符串，否则启动时抛出异常
    private String tokenHeader = "Authorization"; // 默认值为 "Authorization"，符合行业惯例

    /**
     * HTTP 请求中携带访问令牌的请求参数名称
     * <p>
     * 用于解决特殊场景（如 WebSocket 连接）无法通过 Header 传递令牌的问题，此时令牌可通过 URL 参数传递。
     * 例如：配置为 "token" 时，前端可通过 "http://xxx?token=<token>" 传递令牌。
     */
    @NotEmpty(message = "Token Parameter 不能为空")
    private String tokenParameter = "token"; // 默认值为 "token"

    /**
     * Mock 模式的开关
     * <p>
     * Mock 模式通常用于开发或测试环境，开启后可绕过真实认证流程，直接通过预设的 Mock 密钥模拟登录状态，
     * 方便前端联调或接口测试（生产环境必须关闭）。
     */
    @NotNull(message = "mock 模式的开关不能为空")
    // 校验注解：确保配置值不为 null（必须显式配置 true 或 false）
    private Boolean mockEnable = false; // 默认关闭 Mock 模式，保障生产环境安全

    /**
     * Mock 模式的密钥
     * <p>
     * 当开启 Mock 模式时，前端需通过该密钥进行身份验证（如在请求中携带加密后的密钥），
     * 防止未授权访问。生产环境若开启 Mock 模式，必须修改为高强度密钥。
     */
    @NotEmpty(message = "mock 模式的密钥不能为空")
    // 即使 Mock 模式关闭，配置值也不能为空（避免配置遗漏）
    private String mockSecret = "test"; // 默认值为 "test"，实际使用时需修改

    /**
     * 免登录的 URL 列表
     * <p>
     * 配置无需认证即可访问的接口路径（如登录接口、静态资源、公开 API 等），安全框架会跳过对这些路径的认证校验。
     * 支持 Ant 风格路径匹配（如 "/api/login/**", "/static/**"）。
     */
    private List<String> permitAllUrls = Collections.emptyList();
    // 默认值为空列表，即默认所有接口都需要认证

    /**
     * 密码加密器的加密复杂度
     * <p>
     * 用于指定 PasswordEncoder（如 BCryptPasswordEncoder）的加密强度，值越高加密过程越耗时，
     * 但破解难度越大。需在安全性和性能之间权衡（通常建议 4~10 之间）。
     */
    private Integer passwordEncoderLength = 4; // 默认复杂度为 4，适合大多数场景
}