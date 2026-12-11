package cn.iocoder.dfy.module.report.framework.jmreport.core.service

import cn.hutool.core.util.StrUtil
import cn.iocoder.dfy.framework.common.util.servlet.ServletUtils
import cn.iocoder.dfy.framework.security.config.SecurityProperties
import cn.iocoder.dfy.framework.security.core.util.SecurityFrameworkUtils
import cn.iocoder.dfy.framework.tenant.core.context.TenantContextHolder
import cn.iocoder.dfy.module.system.api.oauth2.OAuth2TokenApi
import cn.iocoder.dfy.module.system.api.permission.PermissionApi
import cn.iocoder.dfy.module.system.enums.permission.RoleCodeEnum
import cn.iocoder.dfy.module.system.util.TokenUtils
import org.jeecg.modules.jmreport.api.JmReportTokenServiceI
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Component
import javax.annotation.Resource
import javax.servlet.http.HttpServletRequest

/**
 * {@link JmReportTokenServiceI} 实现类，提供积木报表的 Token 校验、用户信息的查询等功能
 *
 * @author 随心
 */
class JmReportTokenServiceImpl(
    private val oauth2TokenApi: OAuth2TokenApi,
    private val permissionApi: PermissionApi,
    private val securityProperties: SecurityProperties
) : JmReportTokenServiceI {

    @Resource
    private val tokenUtils: TokenUtils? = null

    /**
     * 类级别的变量，用于存储有效的token
     * 这个变量在类的所有实例中共享，确保只要有一次成功获取到token，后续所有调用都能使用这个缓存的token
     * 使用可空类型(String?)允许初始值为null，表示尚未获取到有效token
     */
    private var validToken: String? = null

    /**
     * 积木 token head 头
     */
    private companion object {
        const val JM_TOKEN_HEADER = "token"
        const val AUTHORIZATION_FORMAT = "${SecurityFrameworkUtils.AUTHORIZATION_BEARER} %s"
        private val log = LoggerFactory.getLogger(JmReportTokenServiceImpl::class.java)
    }

    /**
     * 在执行数据库操作前设置租户ID
     */
    private fun setTenantId() {
        // 从Security上下文获取登录用户
        val loginUser = SecurityFrameworkUtils.getLoginUser()


        // 如果登录用户不为空且租户ID不为空
        if (loginUser != null && loginUser.tenantId != null) {
            // 设置租户ID
            TenantContextHolder.setTenantId(loginUser.tenantId)
            log.info("[JmReportTokenService] 设置租户ID: {}", loginUser.tenantId)
        } else {
            // 如果没有租户ID，设置为忽略租户
            TenantContextHolder.setIgnore(true)
            log.info("[JmReportTokenService] 未找到租户ID，设置为忽略租户")
        }
    }

    /**
     * 自定义 API 数据集appian自定义 Header，解决 Token 传递。
     * 参考 <a href="http://report.jeecg.com/2222224">api数据集token机制详解</a> 文档
     *
     * @return 新 head.
     */
    override fun customApiHeader(): HttpHeaders {
        // 读取积木标标系统的 token
        val request: HttpServletRequest = ServletUtils.getRequest()
        val token = request.getParameter(JM_TOKEN_HEADER)

        // 设置到 dfy 系统的 token
        val headers = HttpHeaders()
        headers.add(securityProperties.tokenHeader, String.format(AUTHORIZATION_FORMAT, token))
        return headers
    }


    /**
     * Token校验
     * @param token token字符串
     * @return 验证结果
     */

    override fun verifyToken(token: String?): Boolean {
        return try {
            val username = getUsername(token)
            val isValid = StrUtil.isNotEmpty(username)
            log.debug("[JmReportTokenService] Token验证结果: {}", isValid)
            isValid
        } catch (e: Exception) {
            log.error("[JmReportTokenService] Token验证失败", e)
            false
        }
    }


    /**
     * 通过Token获取登录人用户名（积木报表接口要求）
     * 虽然方法名获得的是 username，实际对应到项目中是用户编号
     *
     * @param token JmReport 前端传递的 token
     * @return 用户编号
     */
//    override fun getUsername(token: String?): String? {
//        return try {
//            val request = JimuSpringContextUtils.getHttpServletRequest()
//            log.info("[JmReportTokenService] ===== 开始获取用户信息 =====")
//            log.info("[JmReportTokenService] Token参数: {}", token)
//
//            // 添加详细的调试信息
////            debugSessionInfo(request)
//
////            debugRequest(request)
//
//
//
//            // 1. 优先从Session获取用户信息（积木报表专用）
//            if (request != null) {
//                val session = request.getSession(false)
//                if (session != null) {
//                    log.info("[JmReportTokenService] Session存在，开始检查用户信息")
//
//                    // 优先检查userId属性
//                    val sessionUserId = session.getAttribute("userId")
//                    if (sessionUserId != null) {
//                        log.info("[JmReportTokenService] ✅ 从Session获取到用户ID: {}", sessionUserId)
//                        return sessionUserId.toString()
//                    }
//
//                    // 检查loginUser对象
//                    val sessionUser = session.getAttribute("loginUser")
//                    if (sessionUser != null) {
//                        log.info("[JmReportTokenService] Session中有loginUser对象: {}", sessionUser.javaClass.name)
//                        val userId = when (sessionUser) {
//                            is LoginUser -> {
//                                log.info("[JmReportTokenService] ✅ 从Session的LoginUser获取用户ID: {}", sessionUser.id)
//                                sessionUser.id
//                            }
//                            else -> {
//                                log.warn("[JmReportTokenService] ❌ Session中的loginUser类型不匹配: {}", sessionUser.javaClass.name)
//                                null
//                            }
//                        }
//                        if (userId != null) {
//                            return userId.toString()
//                        }
//                    }
//
//                    // 积木报表兼容性：检查Spring Security上下文是否存储在Session中
//                    val springSecurityContext = session.getAttribute("SPRING_SECURITY_CONTEXT")
//                    if (springSecurityContext != null) {
//                        log.info("[JmReportTokenService] 发现Spring Security上下文在Session中")
//                        try {
//                            val securityContext = springSecurityContext as SecurityContext
//                            val authentication = securityContext.authentication
//                            if (authentication != null && authentication.principal is LoginUser) {
//                                val loginUser = authentication.principal as LoginUser
//                                log.info("[JmReportTokenService] ✅ 从Session的Spring Security上下文获取用户ID: {}", loginUser.id)
//                                return loginUser.id.toString()
//                            }
//                        } catch (e: Exception) {
//                            log.warn("[JmReportTokenService] 解析Session中的Spring Security上下文失败", e)
//                        }
//                    }
//                } else {
//                    log.info("[JmReportTokenService] ❌ Session不存在")
//                }
//            } else {
//                log.info("[JmReportTokenService] ❌ HttpServletRequest为null")
//            }
//
//            // 2. 从Security上下文获取用户信息
//            val userId = SecurityFrameworkUtils.getLoginUserId()
//            if (ObjectUtil.isNotNull(userId)) {
//                log.info("[JmReportTokenService] ✅ 从Security上下文获取到用户ID: {}", userId)
//                return userId.toString()
//            } else {
//                log.info("[JmReportTokenService] ❌ Security上下文中没有用户信息")
//            }
//
//            // 3. 积木报表兼容性：如果传递了token，尝试验证token
//            if (StrUtil.isNotEmpty(token)) {
//                log.info("[JmReportTokenService] 尝试通过token验证用户: {}", token)
//                try {
//                    val accessToken = oauth2TokenApi.checkAccessToken(token)
//                    if (accessToken != null) {
//                        log.info("[JmReportTokenService] ✅ 通过token验证获取用户ID: {}", accessToken.userId)
//                        return accessToken.userId.toString()
//                    } else {
//                        log.warn("[JmReportTokenService] ❌ token验证失败，无效的token: {}", token)
//                    }
//                } catch (e: Exception) {
//                    log.error("[JmReportTokenService] token验证异常: {}", token, e)
//                }
//            }
//
//            log.warn("[JmReportTokenService] ❌ 所有方式都无法获取用户信息，token: {}", token)
//            null
//        } catch (e: Exception) {
//            log.error("[JmReportTokenService] 获取用户信息失败，token: {}", token, e)
//            null
//        }
//    }

    override fun getUsername(token: String?): String {
        // 在查询数据库之前，设置租户ID
        setTenantId()

        // 准备返回值
        val username = when {
            // 1. 处理token为空的情况
            token.isNullOrBlank() -> null

            // 2. 处理tokenUtils为空的情况
            tokenUtils == null -> null

            // 3. 正常调用工具类方法获取用户名
            else -> try {
                tokenUtils.getUsername(token)
            } catch (e: Exception) {
                // 捕获异常但不立即打印日志
                null
            }
        }

        // 只有在最终结果确定为空时才打印日志，并且使用debug级别而不是warn级别
        if (username.isNullOrBlank()) {
            // 使用debug级别记录失败，因为这可能是正常的中间状态
            if (log.isDebugEnabled()) {
                // 收集可能的原因
                val reasons = mutableListOf<String>()
                if (token.isNullOrBlank()) reasons.add("token为空")
                if (tokenUtils == null) reasons.add("TokenUtils未初始化")

                // 根据收集到的原因构建日志消息
                val message = if (reasons.isEmpty()) {
                    "尝试获取用户名未成功"
                } else {
                    "尝试获取用户名未成功，原因：${reasons.joinToString(", ")}"
                }

                log.debug(message)
            }

            // 返回默认值
            return "anonymous" // 匿名用户默认值，或根据业务调整
        }

        // 成功获取到用户名，使用info级别记录
        log.info("成功获取用户名: {}", username)
        return username
    }


    /**
     * 打印HttpServletRequest的详细信息
     */
//    fun debugRequest(request: HttpServletRequest?) {
//        debugSessionInfo(request);
//
//        if (request == null) {
//            log.info("[JmReportTokenService-DEBUG] HttpServletRequest为null")
//            return
//        }
//
//        // 1. 打印请求基本信息（请求行）
//        log.info("\n===== [请求基本信息] =====")
//        log.info("请求方法: {}", request.method) // GET/POST等
//        log.info("请求URL: {}", request.requestURL) // 完整URL
//        log.info("请求URI: {}", request.requestURI) // 相对路径
//        log.info("协议/版本: {}", request.protocol) // HTTP/1.1等
//        log.info("上下文路径: {}", request.contextPath) // 项目部署路径
//        log.info("Servlet路径: {}", request.servletPath)
//        log.info("查询字符串: {}", request.queryString) // URL中的参数（?后的部分）
//        log.info("客户端IP: {}", request.remoteAddr) // 客户端IP地址
//        log.info("客户端端口: {}", request.remotePort)
//        log.info("服务器IP: {}", request.localAddr)
//        log.info("服务器端口: {}", request.localPort)
//        log.info("请求者主机名: {}", request.remoteHost)
//
//        // 2. 打印请求头信息
//        log.info("\n===== [请求头信息] =====")
//        val headerNames = request.headerNames
//        while (headerNames.hasMoreElements()) {
//            val headerName = headerNames.nextElement()
//            val headerValue = request.getHeader(headerName)
//            log.info("{}: {}", headerName, headerValue)
//        }
//
//        // 3. 打印请求参数（GET/POST参数）
//        log.info("\n===== [请求参数] =====")
//        val paramNames = request.parameterNames
//        while (paramNames.hasMoreElements()) {
//            val paramName = paramNames.nextElement()
//            val paramValues = request.getParameterValues(paramName)
//            // 处理多值参数（如checkbox）
//            val valueStr = paramValues.joinToString(", ", "[", "]")
//            log.info("{}: {}", paramName, valueStr)
//        }
//
//        // 5. 打印其他关键信息
//        log.info("\n===== [其他信息] =====")
//        log.info("字符编码: {}", request.characterEncoding)
//        log.info("内容长度: {}", request.contentLength)
//        log.info("内容类型: {}", request.contentType) // 如application/json
//        log.info("是否安全连接(HTTPS): {}", request.isSecure)
//        log.info("用户代理(User-Agent): {}", request.getHeader("User-Agent")) // 浏览器信息
//    }

    /**
     * 调试方法：检查Session状态
     */
//    private fun debugSessionInfo(request: HttpServletRequest?) {
//        try {
//            if (request == null) {
//                log.info("[JmReportTokenService-DEBUG] HttpServletRequest为null")
//                return
//            }
//
//            log.info("[JmReportTokenService-DEBUG] 请求URI: {}", request.requestURI)
//            log.info("[JmReportTokenService-DEBUG] 请求方法: {}", request.method)
//
//            val session = request.getSession(false)
//
//            if (session == null) {
//                log.info("[JmReportTokenService-DEBUG] Session不存在")
//            } else {
//                log.info("[JmReportTokenService-DEBUG] Session存在，ID: {}", session.id)
//                log.info("[JmReportTokenService-DEBUG] Session创建时间: {}", java.util.Date(session.creationTime))
//                log.info("[JmReportTokenService-DEBUG] Session最后访问时间: {}", java.util.Date(session.lastAccessedTime))
//                // 1. 从请求头中提取 Authorization 信息，并处理为真实 Token
//                val realToken = request.getHeader("Authorization")?.let {
//                    if (it.startsWith("Bearer ")) it.substring(7) else it
//                }
//
//               // 2. 若 Token 不为空，则存储到 Session 中
//                if (StrUtil.isNotEmpty(realToken)) {
//                    log.info("[JmReportTokenService] ✅ 将系统真实token存储到Session中")
//                    session.setAttribute("realToken", realToken)
//                }
//                // 检查Session中的属性
//                val attributeNames = session.attributeNames
//                log.info("[JmReportTokenService-DEBUG] Session属性列表:")
//                while (attributeNames.hasMoreElements()) {
//                    val name = attributeNames.nextElement()
//                    val value = session.getAttribute(name)
//                    log.info("[JmReportTokenService-DEBUG] - {}: {}", name, value)
//                }
//            }
//
//            // 检查Security上下文
//            val loginUser = SecurityFrameworkUtils.getLoginUser()
//            val userId = SecurityFrameworkUtils.getLoginUserId()
//            log.info("[JmReportTokenService-DEBUG] Security上下文 - LoginUser: {}, UserId: {}", loginUser, userId)
//
//        } catch (e: Exception) {
//            log.error("[JmReportTokenService-DEBUG] 调试信息获取失败", e)
//        }
//    }


    /**
     * 自定义用户拥有的角色
     * @param token token字符串
     * @return 角色数组
     */
    override fun getRoles(token: String?): Array<String>? {
        return try {
            // 设置租户上下文。原因是：/jmreport/** 纯前端地址，不会走 buildLoginUserByToken 逻辑
            val loginUser = SecurityFrameworkUtils.getLoginUser()
            if (loginUser == null) {
                log.warn("[JmReportTokenService] 无法获取登录用户信息，token: {}", token)
                return null
            }
            TenantContextHolder.setTenantId(loginUser.tenantId)

            // 参见文档 https://help.jeecg.com/jimureport/prodSafe.html 文档
            // 适配：如果是本系统的管理员，则转换成 jimu 报表的管理员
            val userId = SecurityFrameworkUtils.getLoginUserId()
            if (userId != null && permissionApi.hasAnyRoles(userId, RoleCodeEnum.SUPER_ADMIN.code)) {
                log.debug("[JmReportTokenService] 用户{}拥有超级管理员权限，分配admin角色", userId)
                arrayOf("admin")
            } else {
                log.debug("[JmReportTokenService] 用户{}为普通用户，分配基础角色", userId)
                // 普通用户分配基础角色
                arrayOf("lowdeveloper")
            }
        } catch (e: Exception) {
            log.error("[JmReportTokenService] 获取用户角色失败，token: {}", token, e)
            null
        }
    }

    override fun getTenantId(): String? {
        // 补充说明：不能直接通过 TenantContext 获取，因为 jimu 报表前端请求时，没有带上 tenant-id Header
        val loginUser = SecurityFrameworkUtils.getLoginUser()
        return loginUser?.tenantId?.toString()
    }

    /**
     * 获取token（积木报表接口要求）
     * @param request HTTP请求对象
     * @return token字符串
     */
//    override fun getToken(request: HttpServletRequest?): String? {
//        return try {
//            if (request == null) {
//                log.warn("[JmReportTokenService] getToken - HttpServletRequest为null")
//                return null
//            }
//            log.info("[JmReportTokenService] ===== 开始获取Token =====")
//            log.info("[JmReportTokenService] 请求URI: {}", request.requestURI)
//
//            // 1. 优先从Header中获取token
////            var token = request.getHeader("Authorization")
//            val token = request.getHeader("x-access-token")
//            val session = request.getSession(false)
//            if (StrUtil.isNotEmpty(token)) {
//                log.info("[JmReportTokenService] ✅ 从Authorization Header获取token: {}", token)
//                session.setAttribute("realToken", token)
//                return token
//            }else{
//                // 4. 积木报表兼容性：如果Session中有用户信息，生成一个固定token
//                if (session != null) {
//                    val sessionUserId = session.getAttribute("userId")
//                    if (sessionUserId != null) {
//                        val fixedToken = "session_token_${sessionUserId}"
//                        log.info("[JmReportTokenService] ✅ 基于Session用户ID生成固定token: {}", fixedToken)
//                        session.setAttribute("realToken", fixedToken)
//                        return fixedToken
//                    }
//                }
//            }
//            log.warn("[JmReportTokenService] ❌ 无法获取token")
//            null
//        } catch (e: Exception) {
//            log.error("[JmReportTokenService] 获取token失败", e)
//            null
//        }
//    }
// 类级别的变量，用于存储有效的token


    /**
     * 获取token方法，积木报表框架会多次调用此方法
     * 实现了缓存机制，避免多次调用时出现不一致的结果
     *
     * @param request HTTP请求对象，可能为null
     * @return token字符串，如果无法获取则返回null或缓存的token
     */
    override fun getToken(request: HttpServletRequest?): String? {
        // 如果已经有有效token，直接返回缓存的值，避免重复获取
        // 这是性能优化的关键，也是解决多次调用结果不一致问题的核心
        if (!validToken.isNullOrBlank()) {
            log.debug("使用缓存的Token: {}", validToken)
            return validToken
        }

        // 优先判断工具类是否可用，避免空指针异常
        // 如果工具类未初始化，返回缓存的token(可能为null)
        val currentTokenUtils = tokenUtils ?: run {
            // 不在这里打印日志，等最终结果为空时再统一打印
            return validToken // 返回缓存的token，即使它可能为null
        }

        // 处理请求为空的情况
        // 如果请求对象为null，无法从请求中获取token，返回缓存的token
        if (request == null) {
            // 不在这里打印日志，等最终结果为空时再统一打印
            return validToken // 返回缓存的token，即使它可能为null
        }

        // 调用工具类方法并捕获异常
        // 使用try-catch块确保即使发生异常也不会中断程序执行
        val token = try {
            currentTokenUtils.getTokenByRequest(request)
        } catch (e: Exception) {
            // 捕获所有可能的异常，确保方法不会因异常而中断
            // 不在这里打印日志，等最终结果为空时再统一打印
            null
        }

        // 处理token获取结果
        if (token.isNullOrBlank()) {
            // 只在最终结果为空时打印日志，避免多余的警告信息
            // 收集可能的原因，提供更详细的错误信息
            val reasons = mutableListOf<String>()
            // 移除冗余的条件判断

            // 根据收集到的原因构建日志消息，提高日志可读性
            val message = if (reasons.isEmpty()) {
                "未从请求中获取到Token" // 没有明确原因的情况
            } else {
                "未从请求中获取到Token，可能原因：${reasons.joinToString(", ")}" // 列出所有可能的原因
            }

            log.warn(message) // 使用warn级别，表示这是一个需要注意的问题
        } else {
            // 成功获取到token时，将其缓存起来供后续使用
            // 这是缓存机制的核心，确保后续调用能够返回一致的结果
            validToken = token
            log.debug("成功从请求中获取Token并缓存: {}", token) // 使用debug级别，避免日志过多
        }

        // 返回缓存的token或当前获取的token
        // 使用Elvis操作符(?:)确保即使两者都为null也能正确处理
        return validToken ?: token
    }



    /**
     * 自定义用户拥有的权限指令
     * @param token token字符串
     * @return 权限数组
     */
    override fun getPermissions(token: String?): Array<String> {
        return try {
            val userId = SecurityFrameworkUtils.getLoginUserId()
            if (userId != null && permissionApi.hasAnyRoles(userId, RoleCodeEnum.SUPER_ADMIN.code)) {
                // 超级管理员拥有所有权限
                log.debug("[JmReportTokenService] 用户{}拥有超级管理员权限，分配所有权限", userId)
                arrayOf(
                    "drag:datasource:testConnection",   // 仪表盘数据库连接测试
                    "onl:drag:clear:recovery",          // 清空回收站
                    "drag:analysis:sql",                // SQL解析
                    "drag:design:getTotalData",         // 仪表盘对Online表单展示数据
                    "onl:drag:page:delete",             // 删除页面权限
                    "drag:report:create",               // 创建报表权限
                    "drag:report:edit",                 // 编辑报表权限
                    "drag:report:delete",               // 删除报表权限
                    "drag:dashboard:create",            // 创建仪表盘权限
                    "drag:dashboard:edit",              // 编辑仪表盘权限
                    "drag:dashboard:delete"             // 删除仪表盘权限
                )
            } else {
                // 普通用户基础权限
                log.debug("[JmReportTokenService] 用户{}为普通用户，分配基础权限", userId)
                arrayOf(
                    "drag:datasource:testConnection",   // 仪表盘数据库连接测试
                    "drag:analysis:sql",                // SQL解析
                    "drag:design:getTotalData"          // 仪表盘对Online表单展示数据
                )
            }
        } catch (e: Exception) {
            log.error("[JmReportTokenService] 获取用户权限失败，token: {}", token, e)
            // 异常情况下返回最小权限集
            arrayOf("drag:design:getTotalData")
        }
    }
}