package cn.iocoder.dfy.module.iot.dal.mysql.protocolcategory;

import java.util.*;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolcategory.ProtocolCategoryDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.dfy.module.iot.controller.admin.protocolcategory.vo.*;

/**
 * 协议分类 Mapper
 *
 * @author dfy
 */
@Mapper
public interface ProtocolCategoryMapper extends BaseMapperX<ProtocolCategoryDO> {

    default PageResult<ProtocolCategoryDO> selectPage(ProtocolCategoryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProtocolCategoryDO>()
                .eqIfPresent(ProtocolCategoryDO::getCode, reqVO.getCode())
                .likeIfPresent(ProtocolCategoryDO::getName, reqVO.getName())
                .eqIfPresent(ProtocolCategoryDO::getDescription, reqVO.getDescription())
                .eqIfPresent(ProtocolCategoryDO::getRemark, reqVO.getRemark())
                .eqIfPresent(ProtocolCategoryDO::getSort, reqVO.getSort())
                .eqIfPresent(ProtocolCategoryDO::getVisible, reqVO.getVisible())
                .betweenIfPresent(ProtocolCategoryDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(ProtocolCategoryDO::getExt, reqVO.getExt())
                .orderByDesc(ProtocolCategoryDO::getId));
    }

    default ProtocolCategoryDO selectByCategoryCode(String categoryCode) {
        if (categoryCode == null || categoryCode.isEmpty()) {
            return null;
        }
        return selectOne(new LambdaQueryWrapperX<ProtocolCategoryDO>()
                .eq(ProtocolCategoryDO::getCode, categoryCode));
    }

}