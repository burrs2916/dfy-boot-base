package cn.iocoder.dfy.module.system.api.permission;

import cn.iocoder.dfy.module.system.api.permission.dto.DeptDataPermissionRespDTO;
import cn.iocoder.dfy.module.system.service.permission.PermissionService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Set;

/**
 * 权限 API 实现类
 * <p>
 * 该类实现了权限相关的API接口，作为外部模块调用权限服务的入口，
 * 内部通过依赖注入权限业务层服务（PermissionService）实现具体功能，
 * 主要处理用户角色、权限校验、数据权限等相关操作。
 *
 * @author 鼎飞益智源码
 */
@Service // 标记为Spring服务组件，允许被其他组件注入使用
public class PermissionApiImpl implements PermissionApi {

    // 注入权限业务层服务，实际的权限逻辑由该服务实现
    @Resource
    private PermissionService permissionService;

    /**
     * 根据角色ID集合获取关联的用户角色ID列表
     * <p>
     * 用于查询指定角色集合下所有用户的角色关联ID，通常用于权限批量处理场景。
     *
     * @param roleIds 角色ID集合（如多个角色的主键）
     * @return 用户角色关联ID的集合（表示用户与角色的映射关系ID）
     */
    @Override
    public Set<Long> getUserRoleIdListByRoleIds(Collection<Long> roleIds) {
        // 委托业务层服务查询用户角色关联ID列表
        return permissionService.getUserRoleIdListByRoleId(roleIds);
    }

    /**
     * 检查用户是否拥有指定权限中的任意一个
     * <p>
     * 用于权限校验，判断用户是否具备操作某项功能的权限（如"user:add"、"order:delete"）。
     *
     * @param userId      用户ID
     * @param permissions 权限标识数组（如{"user:view", "user:edit"}）
     * @return true-拥有任意一个权限；false-不拥有任何权限
     */
    @Override
    public boolean hasAnyPermissions(Long userId, String... permissions) {
        // 委托业务层服务进行权限校验
        return permissionService.hasAnyPermissions(userId, permissions);
    }

    /**
     * 检查用户是否拥有指定角色中的任意一个
     * <p>
     * 用于角色校验，判断用户是否属于某个角色（如"admin"、"editor"）。
     *
     * @param userId 用户ID
     * @param roles  角色标识数组（如{"admin", "user"}）
     * @return true-拥有任意一个角色；false-不拥有任何角色
     */
    @Override
    public boolean hasAnyRoles(Long userId, String... roles) {
        // 委托业务层服务进行角色校验
        return permissionService.hasAnyRoles(userId, roles);
    }

    /**
     * 获取用户的部门数据权限配置
     * <p>
     * 用于数据权限控制，返回用户可访问的部门范围（如本人部门、所有部门等），
     * 通常在查询数据时根据该权限过滤数据。
     *
     * @param userId 用户ID
     * @return 部门数据权限DTO，包含数据权限类型、可访问的部门ID列表等信息
     */
    @Override
    public DeptDataPermissionRespDTO getDeptDataPermission(Long userId) {
        // 委托业务层服务查询部门数据权限
        return permissionService.getDeptDataPermission(userId);
    }

}