package cn.iocoder.dfy.module.iot.dal.mysql.protocolinstance;

import java.util.*;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance.ProtocolInstanceKtDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance.ProtocolInstanceKtDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo.*;

/**
 * 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护 Mapper
 *
 * @author dfy
 */
@Mapper
public interface ProtocolInstanceMapper extends BaseMapperX<ProtocolInstanceKtDO> {

    default PageResult<ProtocolInstanceKtDO> selectPage(ProtocolInstancePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProtocolInstanceKtDO>()
                .eqIfPresent(ProtocolInstanceKtDO::getProtocolCode, reqVO.getProtocolCode())
                .eqIfPresent(ProtocolInstanceKtDO::getParserCode, reqVO.getParserCode())
                .eqIfPresent(ProtocolInstanceKtDO::getInstanceCode, reqVO.getInstanceCode())
                .likeIfPresent(ProtocolInstanceKtDO::getInstanceName, reqVO.getInstanceName())
                .eqIfPresent(ProtocolInstanceKtDO::getDesiredState, reqVO.getDesiredState())
                .eqIfPresent(ProtocolInstanceKtDO::getRuntimeState, reqVO.getRuntimeState())
                .eqIfPresent(ProtocolInstanceKtDO::getControlVersion, reqVO.getControlVersion())
                .eqIfPresent(ProtocolInstanceKtDO::getHost, reqVO.getHost())
                .eqIfPresent(ProtocolInstanceKtDO::getPort, reqVO.getPort())
                .eqIfPresent(ProtocolInstanceKtDO::getConfig, reqVO.getConfig())
                .eqIfPresent(ProtocolInstanceKtDO::getRuntimeId, reqVO.getRuntimeId())
                .eqIfPresent(ProtocolInstanceKtDO::getLastHeartbeat, reqVO.getLastHeartbeat())
                .eqIfPresent(ProtocolInstanceKtDO::getLastError, reqVO.getLastError())
                .eqIfPresent(ProtocolInstanceKtDO::getErrorCount, reqVO.getErrorCount())
                .eqIfPresent(ProtocolInstanceKtDO::getNodeId, reqVO.getNodeId())
                .eqIfPresent(ProtocolInstanceKtDO::getEnabled, reqVO.getEnabled())
                .eqIfPresent(ProtocolInstanceKtDO::getVisible, reqVO.getVisible())
                .betweenIfPresent(ProtocolInstanceKtDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(ProtocolInstanceKtDO::getRole, reqVO.getRole())
                .orderByDesc(ProtocolInstanceKtDO::getId));
    }

    default ProtocolInstanceKtDO selectByInstanceCode(String instanceCode) {
        if (instanceCode == null || instanceCode.isEmpty()) {
            return null;
        }
        return selectOne(new LambdaQueryWrapperX<ProtocolInstanceKtDO>()
                .eq(ProtocolInstanceKtDO::getInstanceCode, instanceCode));
    }


    default List<ProtocolInstanceKtDO> selectList(ProtocolInstanceListReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<ProtocolInstanceKtDO>()
                .eqIfPresent(ProtocolInstanceKtDO::getProtocolCode, reqVO.getProtocolCode())
                .eqIfPresent(ProtocolInstanceKtDO::getParserCode, reqVO.getParserCode())
                .eqIfPresent(ProtocolInstanceKtDO::getInstanceCode, reqVO.getInstanceCode())
                .likeIfPresent(ProtocolInstanceKtDO::getInstanceName, reqVO.getInstanceName())
                .eqIfPresent(ProtocolInstanceKtDO::getDesiredState, reqVO.getDesiredState())
                .eqIfPresent(ProtocolInstanceKtDO::getRuntimeState, reqVO.getRuntimeState())
                .eqIfPresent(ProtocolInstanceKtDO::getControlVersion, reqVO.getControlVersion())
                .eqIfPresent(ProtocolInstanceKtDO::getHost, reqVO.getHost())
                .eqIfPresent(ProtocolInstanceKtDO::getPort, reqVO.getPort())
                .eqIfPresent(ProtocolInstanceKtDO::getConfig, reqVO.getConfig())
                .eqIfPresent(ProtocolInstanceKtDO::getRuntimeId, reqVO.getRuntimeId())
                .eqIfPresent(ProtocolInstanceKtDO::getLastHeartbeat, reqVO.getLastHeartbeat())
                .eqIfPresent(ProtocolInstanceKtDO::getLastError, reqVO.getLastError())
                .eqIfPresent(ProtocolInstanceKtDO::getErrorCount, reqVO.getErrorCount())
                .eqIfPresent(ProtocolInstanceKtDO::getNodeId, reqVO.getNodeId())
                .eqIfPresent(ProtocolInstanceKtDO::getEnabled, reqVO.getEnabled())
                .eqIfPresent(ProtocolInstanceKtDO::getVisible, reqVO.getVisible())
                .betweenIfPresent(ProtocolInstanceKtDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(ProtocolInstanceKtDO::getRole, reqVO.getRole())
                .orderByDesc(ProtocolInstanceKtDO::getId));
    }

    default List<ProtocolInstanceKtDO> selectListByNodeId(String nodeId) {
        return selectList(new LambdaQueryWrapperX<ProtocolInstanceKtDO>()
                .eq(ProtocolInstanceKtDO::getNodeId, nodeId));
    }

    default int updateRuntimeStateByNodeId(String nodeId, String runtimeState) {
        ProtocolInstanceKtDO updateEntity = new ProtocolInstanceKtDO();
        updateEntity.setRuntimeState(runtimeState);
        return update(updateEntity, new LambdaQueryWrapperX<ProtocolInstanceKtDO>()
                .eq(ProtocolInstanceKtDO::getNodeId, nodeId));
    }

}