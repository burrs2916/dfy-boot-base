package cn.iocoder.dfy.module.system.dal.mysql.tenant;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.module.system.controller.admin.tenant.vo.tenant.TenantPageReqVO;
import cn.iocoder.dfy.module.system.dal.dataobject.tenant.TenantDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 租户 Mapper
 *
 * @author 鼎飞益智源码
 */
@Mapper
public interface TenantMapper extends BaseMapperX<TenantDO> {

    default PageResult<TenantDO> selectPage(TenantPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TenantDO>()
                .likeIfPresent(TenantDO::getName, reqVO.getName())
                .likeIfPresent(TenantDO::getContactName, reqVO.getContactName())
                .likeIfPresent(TenantDO::getContactMobile, reqVO.getContactMobile())
                .eqIfPresent(TenantDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(TenantDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TenantDO::getId));
    }

    default TenantDO selectByName(String name) {
        List<TenantDO> list = selectList(TenantDO::getName, name);
        if (list.isEmpty()) {
            return null;
        }
        if (list.size() > 1) {
            // 如果有多条记录，返回第一条，避免 TooManyResultsException
            // 建议在数据库层面添加唯一性约束来避免这种情况
            return list.get(0);
        }
        return list.get(0);
    }

    default TenantDO selectByWebsite(String website) {
        List<TenantDO> list = selectList(TenantDO::getWebsite, website);
        if (list.isEmpty()) {
            return null;
        }
        if (list.size() > 1) {
            // 如果有多条记录，返回第一条，避免 TooManyResultsException
            // 建议在数据库层面添加唯一性约束来避免这种情况
            return list.get(0);
        }
        return list.get(0);
    }

    default Long selectCountByPackageId(Long packageId) {
        return selectCount(TenantDO::getPackageId, packageId);
    }

    default List<TenantDO> selectListByPackageId(Long packageId) {
        return selectList(TenantDO::getPackageId, packageId);
    }

}
