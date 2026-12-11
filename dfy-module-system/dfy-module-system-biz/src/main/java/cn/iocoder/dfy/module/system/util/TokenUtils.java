package cn.iocoder.dfy.module.system.util;

import cn.hutool.core.convert.Convert;
import cn.iocoder.dfy.module.system.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import cn.iocoder.dfy.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.dfy.module.system.service.oauth2.OAuth2TokenService;
import cn.iocoder.dfy.module.system.service.user.AdminUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * Token 工具类，用于处理 Token 相关的校验和信息提取
 *
 * @author scott
 * @Date 2019/9/23 14:12
 */
@Slf4j
@Component // 注册为 Spring 组件，确保依赖能被注入
public class TokenUtils {

    // 非静态服务，通过 Spring 注入
    @Resource
    private OAuth2TokenService oauth2TokenService;

    @Resource
    private AdminUserService adminUserService;

    /**
     * 从请求中获取 Token（静态方法，方便外部直接调用）
     *
     * @param request HTTP 请求对象
     * @return Token 字符串，若不存在则返回 null
     */
    public  String getTokenByRequest(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        return request.getParameter("token");
    }

    /**
     * 根据认证Token获取关联的用户名
     *
     * 流程说明：
     * 1. 校验Token合法性（非空校验）
     * 2. 通过Token查询对应的访问令牌信息
     * 3. 从访问令牌中提取用户ID，查询完整用户信息
     * 4. 返回用户的登录用户名
     *
     * @param token 认证Token（OAuth2.0中的access_token）
     * @return 用户名（登录账号），若Token无效/查询失败则返回null
     */
    public String getUsername(String token) {
        // 1. Token空值校验：避免后续空指针异常，提前拦截无效请求
        if (token == null || token.trim().isEmpty()) {
            log.warn("获取用户名失败：Token为空或空白字符串");
            return null;
        }

        // 2. 查询访问令牌信息：通过注入的OAuth2令牌服务获取令牌详情
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.getAccessToken(token);
        if (accessTokenDO == null) {
            log.warn("获取用户名失败：Token不存在或已过期 [token={}]", token);
            return null;
        }

        // 3. 提取用户ID并校验：确保令牌关联了有效用户
        Long userId = accessTokenDO.getUserId();
        if (userId == null) {
            log.warn("获取用户名失败：Token未关联用户ID [token={}]", token);
            return null;
        }

        // 4. 查询用户信息：通过用户服务获取完整用户详情
        AdminUserDO user = adminUserService.getUser(userId);
        if (user == null) {
            log.warn("获取用户名失败：用户不存在 [userId={}, token={}]", userId, token);
            return null;
        }

        // 5. 提取并返回用户名：优先使用用户登录账号
        String username = user.getUsername();
        if (username == null || username.trim().isEmpty()) {
            log.warn("获取用户名失败：用户账号为空 [userId={}, token={}]", userId, token);
            return null;
        }

        log.debug("成功通过Token获取用户名 [username={}, userId={}, token={}]", username, userId, token);
        return username;
    }

}