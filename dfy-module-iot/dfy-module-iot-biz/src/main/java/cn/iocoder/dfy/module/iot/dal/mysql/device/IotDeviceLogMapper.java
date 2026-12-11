package cn.iocoder.dfy.module.iot.dal.mysql.device;

import java.util.*;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.log.IotDeviceLogPageReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备日志 Mapper
 *
 * @author dfy
 */
@Mapper
public interface IotDeviceLogMapper extends BaseMapperX<IotDeviceLogDO> {

    default PageResult<IotDeviceLogDO> selectPage(IotDeviceLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IotDeviceLogDO>()
                .eqIfPresent(IotDeviceLogDO::getProductKey, reqVO.getProductKey())
                .eqIfPresent(IotDeviceLogDO::getDeviceKey, reqVO.getDeviceKey())
                .eqIfPresent(IotDeviceLogDO::getType, reqVO.getType())
                .eqIfPresent(IotDeviceLogDO::getIdentifier, reqVO.getIdentifier())
                .eqIfPresent(IotDeviceLogDO::getContent, reqVO.getContent())
                .betweenIfPresent(IotDeviceLogDO::getReportTime, reqVO.getReportTime())
                .eqIfPresent(IotDeviceLogDO::getTs, reqVO.getTs())
                .betweenIfPresent(IotDeviceLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(IotDeviceLogDO::getId));
    }

}