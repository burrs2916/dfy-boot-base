package cn.iocoder.dfy.module.system.api.oauth2;

import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.module.system.api.oauth2.dto.OAuth2AccessTokenCheckRespDTO;
import cn.iocoder.dfy.module.system.api.oauth2.dto.OAuth2AccessTokenCreateReqDTO;
import cn.iocoder.dfy.module.system.api.oauth2.dto.OAuth2AccessTokenRespDTO;
import cn.iocoder.dfy.module.system.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import cn.iocoder.dfy.module.system.service.oauth2.OAuth2TokenService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * OAuth2.0 Token API 实现类
 * <p>
 * 该类是 OAuth2.0 令牌相关接口的具体实现，负责对接业务层服务，
 * 处理令牌的创建、校验、删除和刷新等核心操作，并完成数据传输对象（DTO）与数据访问对象（DO）的转换。
 *
 * @author 鼎飞益智源码
 */
@Service // 标记为Spring服务组件，使其能被自动扫描和注入
public class OAuth2TokenApiImpl implements OAuth2TokenApi {

    // 注入OAuth2令牌业务层服务，实际的令牌逻辑由该服务实现
    @Resource
    private OAuth2TokenService oauth2TokenService;

    /**
     * 创建访问令牌（Access Token）
     * <p>
     * 根据客户端传入的用户信息、客户端ID和权限范围，调用业务层创建令牌，
     * 并将数据库实体对象（DO）转换为API响应对象（DTO）返回。
     *
     * @param reqDTO 创建令牌的请求参数，包含用户ID、用户类型、客户端ID、权限范围等信息
     * @return 包含令牌信息的响应DTO，如accessToken、refreshToken、过期时间等
     */
    @Override
    public OAuth2AccessTokenRespDTO createAccessToken(OAuth2AccessTokenCreateReqDTO reqDTO) {
        // 调用业务层创建令牌，获取数据库存储的令牌实体（DO）
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.createAccessToken(
                reqDTO.getUserId(), reqDTO.getUserType(), reqDTO.getClientId(), reqDTO.getScopes());
        // 将DO转换为DTO并返回（属性映射通过BeanUtils工具实现）
        return BeanUtils.toBean(accessTokenDO, OAuth2AccessTokenRespDTO.class);
    }

    /**
     * 校验访问令牌的有效性
     * <p>
     * 检查令牌是否存在、未过期，并返回令牌关联的用户和客户端信息。
     *
     * @param accessToken 待校验的访问令牌字符串
     * @return 校验结果DTO，包含令牌有效性、用户ID、客户端ID等信息
     */
    @Override
    public OAuth2AccessTokenCheckRespDTO checkAccessToken(String accessToken) {
        // 调用业务层校验令牌，获取有效的令牌实体（DO）
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.checkAccessToken(accessToken);
        // 将DO转换为校验结果DTO并返回
        return BeanUtils.toBean(accessTokenDO, OAuth2AccessTokenCheckRespDTO.class);
    }

    /**
     * 移除（注销）访问令牌
     * <p>
     * 用于用户登出或令牌失效场景，删除令牌并返回被删除的令牌信息。
     *
     * @param accessToken 待移除的访问令牌字符串
     * @return 被删除的令牌信息DTO，若令牌不存在则返回null
     */
    @Override
    public OAuth2AccessTokenRespDTO removeAccessToken(String accessToken) {
        // 调用业务层删除令牌，获取被删除的令牌实体（DO）
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.removeAccessToken(accessToken);
        // 将DO转换为DTO并返回（若DO为null，DTO也为null）
        return BeanUtils.toBean(accessTokenDO, OAuth2AccessTokenRespDTO.class);
    }

    /**
     * 通过刷新令牌（Refresh Token）获取新的访问令牌
     * <p>
     * 当访问令牌过期时，使用有效的刷新令牌重新生成访问令牌。
     *
     * @param refreshToken 刷新令牌字符串
     * @param clientId     客户端ID（用于验证刷新令牌归属）
     * @return 新生成的访问令牌信息DTO
     */
    @Override
    public OAuth2AccessTokenRespDTO refreshAccessToken(String refreshToken, String clientId) {
        // 调用业务层刷新令牌，获取新的令牌实体（DO）
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.refreshAccessToken(refreshToken, clientId);
        // 将DO转换为DTO并返回
        return BeanUtils.toBean(accessTokenDO, OAuth2AccessTokenRespDTO.class);
    }

}