package cn.iocoder.dfy.module.iot.service.device;

import cn.iocoder.dfy.module.iot.controller.admin.device.vo.device.IotDevicePageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.device.IotDeviceSaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * IoT设备 Service 接口
 *
 * @author dfy
 */
public interface IotDeviceService {

    /**
     * 创建IoT设备
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDevice(@Valid IotDeviceSaveReqVO createReqVO);

    /**
     * 更新IoT设备
     *
     * @param updateReqVO 更新信息
     */
    void updateDevice(@Valid IotDeviceSaveReqVO updateReqVO);

    /**
     * 删除IoT设备
     *
     * @param id 编号
     */
    void deleteDevice(Long id);

    /**
     * 批量删除IoT设备（物理删除）
     *
     * @param ids 编号列表
     */
    void deleteDeviceList(java.util.List<Long> ids);

    /**
     * 批量更新设备所属分组
     *
     * @param ids 设备 ID 列表
     * @param groupId 目标分组 ID
     */
    void updateDeviceGroup(java.util.List<Long> ids, Long groupId);

    /**
     * 获得IoT设备
     *
     * @param id 编号
     * @return IoT设备
     */
    IotDeviceDO getDevice(Long id);

    /**
     * 获得IoT设备分页
     *
     * @param pageReqVO 分页查询
     * @return IoT设备分页
     */
    PageResult<IotDeviceDO> getDevicePage(IotDevicePageReqVO pageReqVO);

    /**
     * 基于产品编码，获得设备数量
     *
     * @param productCode 产品编码
     * @return 设备数量
     */
    Long getDeviceCountByProductCode(Long productCode);

    /**
     * 基于产品编码和状态，获得设备数量
     *
     * @param productCode 产品编码
     * @param state 设备状态
     * @return 设备数量
     */
    Long getDeviceCountByProductCodeAndState(Long productCode, Integer state);

    /**
     * 校验设备是否存在
     *
     * @param id 设备 ID
     * @return 设备对象
     */
    IotDeviceDO validateDeviceExists(Long id);

    /**
     * 同步设备上线
     *
     * @param deviceKey 设备凭证（唯一标识）
     * @param serialNumber 设备序列号（边缘网关设备ID）
     * @param nodeId 边缘节点ID
     * @param macAddress MAC地址
     * @param productCode 产品编码
     * @param protocolInstanceCode 协议实例编码
     * @param ip IP地址
     * @param onlineTime 上线时间
     * @param originalDeviceId 原始设备ID（分控器的原始编号）
     * @param parentDeviceId 父设备ID
     * @param parentProductCode 父产品编码
     * @param deviceType 设备类型显示名
     * @param deviceCategory 设备分类
     * @param deviceTypeRaw 设备类型原始位
     * @param status 设备状态字符串
     */
    void syncDeviceOnline(String deviceKey, String serialNumber, String nodeId, String macAddress,
                          Integer productCode, String protocolInstanceCode,
                          String ip, String onlineTime,
                          String originalDeviceId, String parentDeviceId,
                          Integer parentProductCode, String deviceType,
                          String deviceCategory, Integer deviceTypeRaw,
                          String status, Boolean fault, String faultReason);

    /**
     * 同步设备离线
     *
     * @param deviceKey 设备凭证（唯一标识）
     * @param nodeId 边缘节点ID
     * @param offlineTime 离线时间
     */
    void syncDeviceOffline(String deviceKey, String nodeId, String offlineTime);

    /**
     * 批量同步设备
     *
     * @param nodeId 边缘节点ID
     * @param devices 设备列表
     */
    void syncDevices(String nodeId, List<Map<String, Object>> devices);

    /**
     * 根据节点ID批量更新设备为离线
     *
     * @param nodeId 边缘节点ID
     * @return 更新的设备数量
     */
    int updateDevicesOfflineByNodeId(String nodeId);

    /**
     * 根据协议实例编码批量更新设备为离线
     *
     * @param protocolInstanceCode 协议实例编码
     * @return 更新的设备数量
     */
    int updateDevicesOfflineByProtocolInstanceCode(String protocolInstanceCode);

    /**
     * 获取各产品的设备数量
     *
     * @return 产品编码 -> 设备数量
     */
    Map<Long, Long> getDeviceCountGroupByProductCode();
}
