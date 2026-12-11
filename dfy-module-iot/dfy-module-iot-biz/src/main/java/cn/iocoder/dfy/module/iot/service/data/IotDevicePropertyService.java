package cn.iocoder.dfy.module.iot.service.data;

import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDevicePropertyDO;

import java.util.Map;

public interface IotDevicePropertyService {
    /**
     * 获得设备属性最新数据
     *
     * @param deviceId 设备编号
     * @return 设备属性最新数据
     */
    Map<String, IotDevicePropertyDO> getLatestDeviceProperties(Long deviceId);


    /**
     * 定义设备属性数据的结构
     *
     * @param productId 产品编号
     */
    void defineDevicePropertyData(Long productId);
}
