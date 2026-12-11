package cn.iocoder.dfy.module.system.dal.mysql.user;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.module.system.controller.admin.user.vo.user.UserPageReqVO;
import cn.iocoder.dfy.module.system.dal.dataobject.user.AdminUserDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 管理员用户 Mapper 接口
 *
 * 负责管理员用户（AdminUserDO）的数据库操作，基于 MyBatis-Plus 实现，
 * 提供用户查询、分页、条件筛选等数据访问能力。
 *
 * @author 鼎飞益智源码
 */
@Mapper
public interface AdminUserMapper extends BaseMapperX<AdminUserDO> {

    /**
     * 根据用户名查询管理员用户
     * <p>
     * 用于用户登录、用户名唯一性校验等场景，用户名在系统中通常是唯一的
     *
     * @param username 用户名（账号）
     * @return 管理员用户信息，不存在则返回 null
     */
    default AdminUserDO selectByUsername(String username) {
        // 调用 BaseMapperX 的 selectOne 方法，通过 Lambda 表达式指定查询字段（username）和值
        return selectOne(AdminUserDO::getUsername, username);
    }

    /**
     * 根据邮箱查询管理员用户
     *
     * 用于邮箱验证、找回密码等场景，通常用于确认用户身份
     *
     * @param email 邮箱地址
     * @return 管理员用户信息，不存在则返回 null
     */
    default AdminUserDO selectByEmail(String email) {
        return selectOne(AdminUserDO::getEmail, email);
    }

    /**
     * 根据手机号查询管理员用户
     *
     * 用于手机验证码登录、手机号验证等场景
     *
     * @param mobile 手机号
     * @return 管理员用户信息，不存在则返回 null
     */
    default AdminUserDO selectByMobile(String mobile) {
        return selectOne(AdminUserDO::getMobile, mobile);
    }

    /**
     * 分页查询管理员用户列表
     *
     * 支持多条件筛选，用于管理员后台的用户列表展示，支持分页和排序
     *
     * @param reqVO 分页查询条件（包含用户名、手机号、状态、创建时间等筛选条件）
     * @param deptIds 部门ID集合（用于数据权限过滤，仅查询指定部门的用户）
     * @return 分页结果（包含当前页用户列表和总条数）
     */
    default PageResult<AdminUserDO> selectPage(UserPageReqVO reqVO, Collection<Long> deptIds) {
        // 使用 LambdaQueryWrapperX 构建动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<AdminUserDO>()
                // 若用户名不为空，则模糊匹配
                .likeIfPresent(AdminUserDO::getUsername, reqVO.getUsername())
                // 若手机号不为空，则模糊匹配
                .likeIfPresent(AdminUserDO::getMobile, reqVO.getMobile())
                // 若状态不为空，则精确匹配
                .eqIfPresent(AdminUserDO::getStatus, reqVO.getStatus())
                // 若创建时间范围不为空，则按时间区间查询
                .betweenIfPresent(AdminUserDO::getCreateTime, reqVO.getCreateTime())
                // 若部门ID集合不为空，则查询指定部门下的用户（数据权限控制）
                .inIfPresent(AdminUserDO::getDeptId, deptIds)
                // 按ID倒序排序（默认最新创建的用户排在前面）
                .orderByDesc(AdminUserDO::getId));
    }

    /**
     * 根据昵称模糊查询管理员用户列表
     *
     * 用于用户搜索、昵称联想等场景，支持模糊匹配
     *
     * @param nickname 昵称（支持部分匹配）
     * @return 符合条件的用户列表
     */
    default List<AdminUserDO> selectListByNickname(String nickname) {
        return selectList(new LambdaQueryWrapperX<AdminUserDO>()
                .like(AdminUserDO::getNickname, nickname)); // 模糊匹配昵称
    }

    /**
     * 根据状态查询管理员用户列表
     *
     * 用于统计特定状态的用户（如启用/禁用状态）、批量操作等场景
     *
     * @param status 状态值（参考 UserStatusEnum 枚举）
     * @return 符合条件的用户列表
     */
    default List<AdminUserDO> selectListByStatus(Integer status) {
        return selectList(AdminUserDO::getStatus, status);
    }

    /**
     * 根据部门ID集合查询管理员用户列表
     *
     * 用于查询指定部门下的所有用户，通常用于部门人员管理、数据权限过滤等场景
     *
     * @param deptIds 部门ID集合
     * @return 符合条件的用户列表
     */
    default List<AdminUserDO> selectListByDeptIds(Collection<Long> deptIds) {
        return selectList(AdminUserDO::getDeptId, deptIds);
    }


    /**
     * 根据ID更新用户头像
     * @param userDO 包含用户ID和新头像地址的对象
     * @return 影响的行数
     */

    default int updateAvatarById(AdminUserDO userDO) {
        // 1. 校验参数（确保 userDO.getId() 和 userDO.getAvatar() 非空）
        if (userDO.getId() == null || userDO.getAvatar() == null) {
            throw new IllegalArgumentException("用户ID和头像地址不能为空");
        }

        // 2. 构建更新条件：update_time 传入 LocalDateTime 对象
        LambdaUpdateWrapper<AdminUserDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AdminUserDO::getId, userDO.getId())
                .set(AdminUserDO::getAvatar, userDO.getAvatar())
                // 关键修复：用 LocalDateTime.now() 获取当前时间（自动转为数据库 datetime 格式）
                .set(AdminUserDO::getUpdateTime, LocalDateTime.now());

        // 3. 执行更新
        return update(null, updateWrapper);
    }
}
