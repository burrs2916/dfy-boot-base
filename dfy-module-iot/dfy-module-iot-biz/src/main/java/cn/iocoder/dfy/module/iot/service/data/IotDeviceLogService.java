package cn.iocoder.dfy.module.iot.service.data;

import java.util.*;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.log.IotDeviceLogPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.log.IotDeviceLogSaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceLogDO;

import javax.validation.Valid;

/**
 * 设备日志 Service 接口
 *
 * @author dfy
 */
public interface IotDeviceLogService {

    /**
     * 创建设备日志
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    String createDeviceLog(@Valid IotDeviceLogSaveReqVO createReqVO);

    /**
     * 更新设备日志
     *
     * @param updateReqVO 更新信息
     */
    void updateDeviceLog(@Valid IotDeviceLogSaveReqVO updateReqVO);

    /**
     * 删除设备日志
     *
     * @param id 编号
     */
    void deleteDeviceLog(String id);

    /**
     * 获得设备日志
     *
     * @param id 编号
     * @return 设备日志
     */
    IotDeviceLogDO getDeviceLog(String id);

    /**
     * 获得设备日志分页
     *
     * @param pageReqVO 分页查询
     * @return 设备日志分页
     */
    PageResult<IotDeviceLogDO> getDeviceLogPage(IotDeviceLogPageReqVO pageReqVO);

}