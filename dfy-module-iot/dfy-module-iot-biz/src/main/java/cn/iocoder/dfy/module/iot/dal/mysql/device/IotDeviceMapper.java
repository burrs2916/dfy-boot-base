package cn.iocoder.dfy.module.iot.dal.mysql.device;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.device.IotDevicePageReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import java.time.LocalDateTime;

/**
 * IoT设备 Mapper
 *
 * @author dfy
 */
@Mapper
public interface IotDeviceMapper extends BaseMapperX<IotDeviceDO> {

    default PageResult<IotDeviceDO> selectPage(IotDevicePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IotDeviceDO>()
                .eqIfPresent(IotDeviceDO::getDeviceKey, reqVO.getDeviceKey())
                .eqIfPresent(IotDeviceDO::getDeviceId, reqVO.getDeviceId())
                .eqIfPresent(IotDeviceDO::getParentDeviceId, reqVO.getParentDeviceId())
                .eqIfPresent(IotDeviceDO::getSerialNumber, reqVO.getSerialNumber())
                .likeIfPresent(IotDeviceDO::getNickname, reqVO.getNickname())
                .eqIfPresent(IotDeviceDO::getDeviceGroupId, reqVO.getDeviceGroupId())
                .eqIfPresent(IotDeviceDO::getProductCode, reqVO.getProductCode())
                .inIfPresent(IotDeviceDO::getProductCode, reqVO.getProductCodes())
                .eqIfPresent(IotDeviceDO::getParentProductCode, reqVO.getParentProductCode())
                .eqIfPresent(IotDeviceDO::getNodeId, reqVO.getNodeId())
                .eqIfPresent(IotDeviceDO::getProtocolInstanceCode, reqVO.getProtocolInstanceCode())
                .eqIfPresent(IotDeviceDO::getState, reqVO.getState())
                .betweenIfPresent(IotDeviceDO::getOnlineTime, reqVO.getOnlineTime())
                .betweenIfPresent(IotDeviceDO::getOfflineTime, reqVO.getOfflineTime())
                .eqIfPresent(IotDeviceDO::getIp, reqVO.getIp())
                .eqIfPresent(IotDeviceDO::getMacAddress, reqVO.getMacAddress())
                .likeIfPresent(IotDeviceDO::getDeviceTags, reqVO.getDeviceTags())
                .eqIfPresent(IotDeviceDO::getDeviceCategory, reqVO.getDeviceCategory())
                .betweenIfPresent(IotDeviceDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(IotDeviceDO::getId));
    }

    default Long selectCountByProductCode(Long productCode) {
        return selectCount(IotDeviceDO::getProductCode, productCode);
    }

    default Long selectCountByProductCodeAndState(Long productCode, Integer state) {
        return selectCount(new LambdaQueryWrapperX<IotDeviceDO>()
                .eq(IotDeviceDO::getProductCode, productCode)
                .eq(IotDeviceDO::getState, state));
    }

    default IotDeviceDO selectByDeviceKey(String deviceKey) {
        return selectOne(IotDeviceDO::getDeviceKey, deviceKey);
    }

    default IotDeviceDO selectByDeviceId(String deviceId) {
        return selectOne(IotDeviceDO::getDeviceId, deviceId);
    }

    /**
     * 按 device_key 查询 id（包含已逻辑删除的行）
     * 用于设备重新上线时恢复软删数据：deleted=0 的查询查不到，但 uk_device_key 唯一键仍被占用
     * 原生 SQL 不带 deleted 过滤；tenant_id 由多租户拦截器自动追加
     */
    @org.apache.ibatis.annotations.Select("SELECT id FROM iot_device WHERE device_key = #{deviceKey} LIMIT 1")
    Long selectIdIncludeDeletedByDeviceKey(@Param("deviceKey") String deviceKey);

    /** 按 device_id 查询 id（包含已逻辑删除的行），用途同上 */
    @org.apache.ibatis.annotations.Select("SELECT id FROM iot_device WHERE device_id = #{deviceId} LIMIT 1")
    Long selectIdIncludeDeletedByDeviceId(@Param("deviceId") String deviceId);

    /** 恢复被逻辑删除的设备（deleted 1 -> 0） */
    @Update("UPDATE iot_device SET deleted = 0, update_time = #{updateTime} WHERE id = #{id}")
    int restoreById(@Param("id") Long id, @Param("updateTime") LocalDateTime updateTime);

    @Update("UPDATE iot_device SET state = 0, offline_time = #{offlineTime} WHERE node_id = #{nodeId} AND state = 1")
    int updateOfflineByNodeId(@Param("nodeId") String nodeId, @Param("offlineTime") LocalDateTime offlineTime);

    @Update("UPDATE iot_device SET state = 0, offline_time = #{offlineTime} WHERE protocol_instance_code = #{protocolInstanceCode} AND state = 1")
    int updateOfflineByProtocolInstanceCode(@Param("protocolInstanceCode") String protocolInstanceCode, @Param("offlineTime") LocalDateTime offlineTime);

    /**
     * 刷新设备最后心跳时间（属性/事件上报时调用，避免心跳超时离线检测误杀仍在上报的设备）
     */
    @Update("UPDATE iot_device SET last_heartbeat = #{now} WHERE device_key = #{deviceKey}")
    int updateLastHeartbeatByDeviceKey(@Param("deviceKey") String deviceKey, @Param("now") LocalDateTime now);

    @Update("DELETE FROM iot_device WHERE parent_device_id = #{parentDeviceId}")
    int deleteByParentDeviceId(@Param("parentDeviceId") String parentDeviceId);

    @Update("DELETE FROM iot_device WHERE serial_number LIKE CONCAT(#{parentSerialNumber}, '\\_%')")
    int deleteByParentSerialNumber(@Param("parentSerialNumber") String parentSerialNumber);

    @org.apache.ibatis.annotations.Select("SELECT product_code, COUNT(*) as count FROM iot_device WHERE deleted = 0 GROUP BY product_code")
    java.util.List<java.util.Map<String, Object>> selectDeviceCountGroupByProductCode();

    /**
     * 物理删除（不走 @TableLogic 软删）：实际执行 DELETE FROM iot_device，租户插件自动注入 tenant_id
     */
    @Update("DELETE FROM iot_device WHERE id = #{id}")
    int deleteDevicePhysical(@Param("id") Long id);

    /**
     * 批量物理删除：实际执行 DELETE FROM iot_device WHERE id IN (...)，租户插件自动注入 tenant_id
     */
    @Update("<script>DELETE FROM iot_device WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' close=')' separator=','>#{id}</foreach>" +
            "</script>")
    int deleteDevicePhysicalBatch(@Param("ids") java.util.Collection<Long> ids);

    /**
     * 批量更新设备所属分组：SET device_group_id = #{groupId} WHERE id IN (...)
     */
    @Update("<script>UPDATE iot_device SET device_group_id = #{groupId} WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' close=')' separator=','>#{id}</foreach>" +
            "</script>")
    int updateDeviceGroupIds(@Param("ids") java.util.Collection<Long> ids, @Param("groupId") Long groupId);

    /**
     * 清空某分组下所有设备的 device_group_id（删除分组前调用，避免悬空引用）
     */
    @Update("UPDATE iot_device SET device_group_id = NULL WHERE device_group_id = #{groupId}")
    int clearDeviceGroupByGroupId(@Param("groupId") Long groupId);

    /**
     * 查询在线（state=1）且心跳超时的设备列表
     */
    default java.util.List<IotDeviceDO> selectOnlineDevicesWithHeartbeatBefore(LocalDateTime heartbeatThreshold) {
        return selectList(new LambdaQueryWrapperX<IotDeviceDO>()
                .eq(IotDeviceDO::getState, 1)
                .lt(IotDeviceDO::getLastHeartbeat, heartbeatThreshold)
                .isNotNull(IotDeviceDO::getLastHeartbeat));
    }

    /**
     * 批量更新指定主控器下所有在线子设备为离线（仅一级子设备）
     */
    @Update("UPDATE iot_device SET state = 0, status = 'offline', offline_time = #{offlineTime} WHERE parent_device_id = #{parentDeviceId} AND state = 1 AND deleted = 0")
    int updateSubDevicesOfflineByParentDeviceId(@Param("parentDeviceId") String parentDeviceId, @Param("offlineTime") LocalDateTime offlineTime);

    /**
     * 递归更新指定主控器下所有子设备（分控器+传感器）为离线
     * 先更新一级子设备（分控器），再更新分控器下的二级子设备（传感器）
     * @return 受影响的总行数
     */
    default int updateAllSubDevicesOfflineByParentDeviceId(String parentDeviceId, LocalDateTime offlineTime) {
        // 第一级：更新主控器下的直接子设备（分控器）
        int firstLevel = updateSubDevicesOfflineByParentDeviceId(parentDeviceId, offlineTime);
        // 第二级：更新分控器下的子设备（传感器）
        // 查找主控器下所有分控器的 device_id，然后逐个更新其子设备
        int secondLevel = 0;
        java.util.List<IotDeviceDO> subControllers = selectList(new LambdaQueryWrapperX<IotDeviceDO>()
                .eq(IotDeviceDO::getParentDeviceId, parentDeviceId)
                .eq(IotDeviceDO::getDeviceCategory, "sub_controller"));
        for (IotDeviceDO subController : subControllers) {
            secondLevel += updateSubDevicesOfflineByParentDeviceId(subController.getDeviceId(), offlineTime);
        }
        return firstLevel + secondLevel;
    }
}
