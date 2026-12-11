

package cn.iocoder.dfy.module.iot.service.device;

import java.util.*;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.group.IotDeviceGroupPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.group.IotDeviceGroupSaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceGroupDO;

import javax.validation.Valid;

/**
 * 设备分组 Service 接口
 *
 * @author dfy
 */
public interface IotDeviceGroupService{

    /**
     * 创建设备分组
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDeviceGroup(@Valid IotDeviceGroupSaveReqVO createReqVO);

    /**
     * 更新设备分组
     *
     * @param updateReqVO 更新信息
     */
    void updateDeviceGroup(@Valid IotDeviceGroupSaveReqVO updateReqVO);

    /**
     * 删除设备分组
     *
     * @param id 编号
     */
    void deleteDeviceGroup(Long id);

    /**
     * 获得设备分组
     *
     * @param id 编号
     * @return 设备分组
     */
    IotDeviceGroupDO getDeviceGroup(Long id);

    /**
     * 获得设备分组分页
     *
     * @param pageReqVO 分页查询
     * @return 设备分组分页
     */
    PageResult<IotDeviceGroupDO> getDeviceGroupPage(IotDeviceGroupPageReqVO pageReqVO);

    /**
     * 获得设备分组列表
     *
     * @param status 状态
     * @return 设备分组列表
     */
    List<IotDeviceGroupDO> getDeviceGroupListByStatus(Integer status);
}