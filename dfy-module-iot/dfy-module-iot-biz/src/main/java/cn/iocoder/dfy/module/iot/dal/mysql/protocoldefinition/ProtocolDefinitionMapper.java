package cn.iocoder.dfy.module.iot.dal.mysql.protocoldefinition;

import java.util.*;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocoldefinition.ProtocolDefinitionDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.dfy.module.iot.controller.admin.protocoldefinition.vo.*;

/**
 * 协议定义 Mapper
 *
 * @author dfy
 */
@Mapper
public interface ProtocolDefinitionMapper extends BaseMapperX<ProtocolDefinitionDO> {

    default PageResult<ProtocolDefinitionDO> selectPage(ProtocolDefinitionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProtocolDefinitionDO>()
                .eqIfPresent(ProtocolDefinitionDO::getCode, reqVO.getCode())
                .likeIfPresent(ProtocolDefinitionDO::getName, reqVO.getName())
                .eqIfPresent(ProtocolDefinitionDO::getCategoryCode, reqVO.getCategoryCode())
                .eqIfPresent(ProtocolDefinitionDO::getEnabled, reqVO.getEnabled())
                .eqIfPresent(ProtocolDefinitionDO::getVisible, reqVO.getVisible())
                .eqIfPresent(ProtocolDefinitionDO::getConfigurable, reqVO.getConfigurable())
                .eqIfPresent(ProtocolDefinitionDO::getDefaultPort, reqVO.getDefaultPort())
                .eqIfPresent(ProtocolDefinitionDO::getDefaultConfig, reqVO.getDefaultConfig())
                .eqIfPresent(ProtocolDefinitionDO::getTransportType, reqVO.getTransportType())
                .eqIfPresent(ProtocolDefinitionDO::getDescription, reqVO.getDescription())
                .betweenIfPresent(ProtocolDefinitionDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProtocolDefinitionDO::getId));
    }

}