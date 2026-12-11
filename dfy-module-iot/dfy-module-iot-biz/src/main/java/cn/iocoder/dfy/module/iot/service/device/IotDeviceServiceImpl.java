package cn.iocoder.dfy.module.iot.service.device;

import cn.iocoder.dfy.module.iot.controller.admin.device.vo.device.IotDevicePageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.device.IotDeviceSaveReqVO;
import cn.iocoder.dfy.framework.common.enums.UserTypeEnum;
import cn.iocoder.dfy.module.infra.api.websocket.WebSocketSenderApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceGroupDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.module.iot.dal.mysql.device.IotDeviceMapper;
import cn.iocoder.dfy.module.iot.dal.mysql.device.IotDeviceGroupMapper;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants.*;

/**
 * IoT设备 Service 实现类
 *
 * @author dfy
 */
@Slf4j
@Service
@Validated
public class IotDeviceServiceImpl implements IotDeviceService {

    @Resource
    private IotDeviceMapper deviceMapper;

    @Resource
    private IotDeviceGroupMapper deviceGroupMapper;

    @Resource
    private WebSocketSenderApi webSocketSenderApi;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    /** WebSocket 推送的消息类型 */
    private static final String WS_MESSAGE_TYPE_DEVICE_STATUS = "device-status-change";

    /**
     * 推送设备状态变更消息给前端
     */
    private void pushDeviceStatusChange(IotDeviceDO device) {
        try {
            Map<String, Object> msg = new HashMap<>();
            msg.put("id", device.getId());
            msg.put("deviceKey", device.getDeviceKey());
            msg.put("state", device.getState());
            msg.put("status", device.getStatus());
            msg.put("faultReason", device.getFaultReason());
            msg.put("deviceCategory", device.getDeviceCategory());
            msg.put("deviceType", device.getDeviceType());
            msg.put("productCode", device.getProductCode());
            msg.put("onlineTime", device.getOnlineTime() != null ? device.getOnlineTime().toString() : null);
            msg.put("offlineTime", device.getOfflineTime() != null ? device.getOfflineTime().toString() : null);
            webSocketSenderApi.sendObject(UserTypeEnum.ADMIN.getValue(), WS_MESSAGE_TYPE_DEVICE_STATUS, msg);
        } catch (Exception e) {
            log.warn("推送设备状态变更消息失败 - deviceKey: {}, error: {}", device.getDeviceKey(), e.getMessage());
        }
    }

    /** 清理设备数据中的无效值：字符串"null"→null，parent_product_code=0→null */
    private void sanitizeDevice(IotDeviceDO device) {
        // 清理字符串 "null"（防御性兜底，正常由 CloudMqttSubscriber.safeText 阻止）
        if ("null".equals(device.getOriginalDeviceId())) { device.setOriginalDeviceId(null); }
        if ("null".equals(device.getParentDeviceId()))   { device.setParentDeviceId(null); }
        if ("null".equals(device.getIp()))               { device.setIp(null); }
        if ("null".equals(device.getMacAddress()))        { device.setMacAddress(null); }
        if ("null".equals(device.getProtocolInstanceCode())) { device.setProtocolInstanceCode(null); }
        // 主设备/无父设备时 parent_product_code 应为 null 而非 0
        if (device.getParentProductCode() != null && device.getParentProductCode() == 0) {
            device.setParentProductCode(null);
        }
    }

    @Override
    public Long createDevice(IotDeviceSaveReqVO createReqVO) {
        IotDeviceDO device = BeanUtils.toBean(createReqVO, IotDeviceDO.class);
        deviceMapper.insert(device);
        return device.getId();
    }

    @Override
    public void updateDevice(IotDeviceSaveReqVO updateReqVO) {
        validateDeviceExists(updateReqVO.getId());
        IotDeviceDO updateObj = BeanUtils.toBean(updateReqVO, IotDeviceDO.class);
        deviceMapper.updateById(updateObj);
    }

    @Override
    public void deleteDevice(Long id) {
        IotDeviceDO device = validateDeviceExists(id);
        Long oldGroupId = device.getDeviceGroupId();
        // 物理删除：直接 DELETE 行，不走 @TableLogic 软删
        deviceMapper.deleteDevicePhysical(id);
        // 维护原分组设备数
        refreshGroupCount(oldGroupId);
    }

    @Override
    public void deleteDeviceList(java.util.List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        // 记录受影响的分组，用于重算设备数
        java.util.Set<Long> oldGroupIds = new java.util.HashSet<>();
        List<IotDeviceDO> toDelete = deviceMapper.selectList(
                new LambdaQueryWrapperX<IotDeviceDO>().in(IotDeviceDO::getId, ids));
        for (IotDeviceDO d : toDelete) {
            if (d.getDeviceGroupId() != null) {
                oldGroupIds.add(d.getDeviceGroupId());
            }
        }
        // 物理删除：直接 DELETE 行，不走 @TableLogic 软删
        deviceMapper.deleteDevicePhysicalBatch(ids);
        // 维护原分组设备数
        for (Long groupId : oldGroupIds) {
            refreshGroupCount(groupId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDeviceGroup(List<Long> ids, Long groupId) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        // 校验分组存在
        if (deviceGroupMapper.selectById(groupId) == null) {
            throw exception(DEVICE_GROUP_NOT_EXISTS);
        }
        // 受影响的分组：新分组 + 受影响设备的旧分组，用于重算设备数
        java.util.Set<Long> affectedGroups = new java.util.HashSet<>();
        affectedGroups.add(groupId);
        List<IotDeviceDO> devices = deviceMapper.selectList(
                new LambdaQueryWrapperX<IotDeviceDO>().in(IotDeviceDO::getId, ids));
        for (IotDeviceDO d : devices) {
            if (d.getDeviceGroupId() != null) {
                affectedGroups.add(d.getDeviceGroupId());
            }
        }
        // 批量更新设备所属分组
        deviceMapper.updateDeviceGroupIds(ids, groupId);
        // 重算相关分组设备数
        for (Long gId : affectedGroups) {
            refreshGroupCount(gId);
        }
    }

    /** 重算指定分组的设备数并写回 device_count */
    private void refreshGroupCount(Long groupId) {
        if (groupId == null) {
            return;
        }
        Long count = deviceMapper.selectCount(IotDeviceDO::getDeviceGroupId, groupId);
        IotDeviceGroupDO group = deviceGroupMapper.selectById(groupId);
        if (group != null) {
            group.setDeviceCount(count);
            deviceGroupMapper.updateById(group);
        }
    }

    @Override
    public IotDeviceDO validateDeviceExists(Long id) {
        IotDeviceDO device = deviceMapper.selectById(id);
        if (device == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
        return device;
    }

    @Override
    public IotDeviceDO getDevice(Long id) {
        return deviceMapper.selectById(id);
    }

    @Override
    public PageResult<IotDeviceDO> getDevicePage(IotDevicePageReqVO pageReqVO) {
        return deviceMapper.selectPage(pageReqVO);
    }

    @Override
    public Long getDeviceCountByProductCode(Long productCode) {
        return deviceMapper.selectCountByProductCode(productCode);
    }

    @Override
    public Long getDeviceCountByProductCodeAndState(Long productCode, Integer state) {
        return deviceMapper.selectCountByProductCodeAndState(productCode, state);
    }

    @Override
    public void syncDeviceOnline(String deviceKey, String serialNumber, String nodeId, String macAddress,
                                  Integer productCode, String protocolInstanceCode,
                                  String ip, String onlineTime,
                                  String originalDeviceId, String parentDeviceId,
                                  Integer parentProductCode, String deviceType,
                                  String deviceCategory, Integer deviceTypeRaw,
                                  String status, Boolean fault, String faultReason) {
        log.info("同步设备上线 - deviceKey: {}, serialNumber: {}, nodeId: {}, deviceCategory: {}, parentDeviceId: {}",
                deviceKey, serialNumber, nodeId, deviceCategory, parentDeviceId);

        // 先按 device_key 查找，找不到再按 device_id 查找（防止重复创建）
        IotDeviceDO existingDevice = deviceMapper.selectByDeviceKey(deviceKey);
        if (existingDevice == null && serialNumber != null && !serialNumber.isEmpty()) {
            existingDevice = deviceMapper.selectByDeviceId(serialNumber);
        }

        IotDeviceDO device;
        if (existingDevice != null) {
            existingDevice.setNodeId(nodeId);
            existingDevice.setDeviceId(serialNumber);
            if (serialNumber != null) {
                existingDevice.setSerialNumber(serialNumber);
            }
            if (macAddress != null) {
                existingDevice.setMacAddress(macAddress);
            }
            if (productCode != null) {
                existingDevice.setProductCode(productCode.longValue());
            }
            if (protocolInstanceCode != null) {
                existingDevice.setProtocolInstanceCode(protocolInstanceCode);
            }
            if (ip != null) {
                existingDevice.setIp(ip);
            }
            // 子设备字段
            if (originalDeviceId != null) {
                existingDevice.setOriginalDeviceId(originalDeviceId);
            }
            if (parentDeviceId != null) {
                existingDevice.setParentDeviceId(parentDeviceId);
            }
            if (parentProductCode != null) {
                existingDevice.setParentProductCode(parentProductCode.longValue());
            }
            if (deviceType != null) {
                existingDevice.setDeviceType(deviceType);
            }
            if (deviceCategory != null) {
                existingDevice.setDeviceCategory(deviceCategory);
            }
            if (deviceTypeRaw != null) {
                existingDevice.setDeviceTypeRaw(deviceTypeRaw);
            }
            if (status != null) {
                existingDevice.setStatus(status);
            }
            // fault=true 时覆盖 status 为 "fault"
            if (fault != null && fault) {
                existingDevice.setStatus("fault");
            }
            if (faultReason != null) {
                existingDevice.setFaultReason(faultReason);
            }
            existingDevice.setState(1);
            LocalDateTime parsedTime = parseDateTime(onlineTime);
            if (parsedTime != null) {
                existingDevice.setOnlineTime(parsedTime);
                existingDevice.setLastHeartbeat(parsedTime);
            }
            device = existingDevice;
        } else {
            device = new IotDeviceDO();
            device.setDeviceKey(deviceKey);
            device.setDeviceId(serialNumber);
            device.setSerialNumber(serialNumber);
            device.setNodeId(nodeId);
            device.setMacAddress(macAddress);
            if (productCode != null) {
                device.setProductCode(productCode.longValue());
            }
            device.setProtocolInstanceCode(protocolInstanceCode);
            device.setIp(ip);
            // 子设备字段
            device.setOriginalDeviceId(originalDeviceId);
            device.setParentDeviceId(parentDeviceId);
            if (parentProductCode != null) {
                device.setParentProductCode(parentProductCode.longValue());
            }
            device.setDeviceType(deviceType);
            device.setDeviceCategory(deviceCategory);
            if (deviceTypeRaw != null) {
                device.setDeviceTypeRaw(deviceTypeRaw);
            }
            device.setStatus(fault != null && fault ? "fault" : status);
            device.setFaultReason(faultReason);
            device.setState(1);
            LocalDateTime parsedTime = parseDateTime(onlineTime);
            if (parsedTime != null) {
                device.setOnlineTime(parsedTime);
                device.setLastHeartbeat(parsedTime);
            }
        }

        // 清理无效值后写入
        sanitizeDevice(device);

        if (existingDevice != null) {
            deviceMapper.updateById(device);
            log.info("设备上线更新成功 - deviceKey: {}, id: {}, deviceCategory: {}", deviceKey, device.getId(), deviceCategory);
        } else {
            try {
                deviceMapper.insert(device);
                log.info("设备上线创建成功 - deviceKey: {}, id: {}, deviceCategory: {}", deviceKey, device.getId(), deviceCategory);
            } catch (DuplicateKeyException e) {
                // 设备曾被逻辑删除（deleted=1）：device_key/device_id 查询被过滤走了 insert，
                // 但 uk_device_key 唯一键仍被软删行占用。恢复该行并写入上线状态。
                if (!restoreSoftDeletedDevice(device, deviceKey, serialNumber)) {
                    throw e;
                }
            }
        }

        // 推送设备状态变更
        pushDeviceStatusChange(device);
    }

    /**
     * 恢复被逻辑删除的设备并写入最新状态。
     * 场景：设备在云端被删除后重新上线/同步——按 device_key/device_id 查询（deleted=0）查不到走了 insert，
     * 但唯一键仍被软删行占用，insert 抛 DuplicateKeyException。
     *
     * @return true=恢复成功并已写入；false=没有找到软删行（调用方应继续抛出原异常）
     */
    private boolean restoreSoftDeletedDevice(IotDeviceDO device, String deviceKey, String deviceId) {
        Long deletedId = deviceKey != null ? deviceMapper.selectIdIncludeDeletedByDeviceKey(deviceKey) : null;
        if (deletedId == null && deviceId != null && !deviceId.isEmpty()) {
            deletedId = deviceMapper.selectIdIncludeDeletedByDeviceId(deviceId);
        }
        if (deletedId == null) {
            return false;
        }
        device.setId(deletedId);
        deviceMapper.restoreById(deletedId, LocalDateTime.now());
        deviceMapper.updateById(device);
        log.info("设备曾被删除，已恢复并写入最新状态 - deviceKey: {}, deviceId: {}, id: {}", deviceKey, deviceId, deletedId);
        return true;
    }

    @Override
    public void syncDeviceOffline(String deviceKey, String nodeId, String offlineTime) {
        log.info("同步设备离线 - deviceKey: {}, nodeId: {}", deviceKey, nodeId);

        IotDeviceDO existingDevice = deviceMapper.selectByDeviceKey(deviceKey);

        if (existingDevice != null) {
            existingDevice.setState(0);
            existingDevice.setStatus("offline");
            existingDevice.setFaultReason(null);
            LocalDateTime parsedTime = parseDateTime(offlineTime);
            if (parsedTime != null) {
                existingDevice.setOfflineTime(parsedTime);
                existingDevice.setLastHeartbeat(parsedTime);
            }
            deviceMapper.updateById(existingDevice);
            log.info("设备离线更新成功 - deviceKey: {}, id: {}", deviceKey, existingDevice.getId());

            // 联动：主控器离线时，递归将其所有子设备（分控器+传感器）也标记为离线
            String parentDeviceId = existingDevice.getDeviceId();
            if (parentDeviceId != null && !parentDeviceId.isEmpty()
                    && (existingDevice.getDeviceCategory() == null
                        || "main_controller".equals(existingDevice.getDeviceCategory()))) {
                int subCount = deviceMapper.updateAllSubDevicesOfflineByParentDeviceId(
                        parentDeviceId, LocalDateTime.now());
                if (subCount > 0) {
                    log.info("联动更新子设备离线 - parentDeviceId: {}, 子设备数量: {}", parentDeviceId, subCount);
                }
            }

            // 推送设备状态变更
            pushDeviceStatusChange(existingDevice);
        } else {
            log.warn("设备离线但未找到设备记录 - deviceKey: {}", deviceKey);
        }
    }

    @Override
    public void syncDevices(String nodeId, List<Map<String, Object>> devices) {
        log.info("批量同步设备 - nodeId: {}, 设备数量: {}", nodeId, devices.size());

        for (Map<String, Object> deviceData : devices) {
            String deviceKey = (String) deviceData.get("device_key");
            String deviceId = (String) deviceData.get("device_id");
            // device_key 为空时 fallback 到 device_id
            String lookupKey = (deviceKey != null && !deviceKey.isEmpty()) ? deviceKey : deviceId;
            if (lookupKey == null || lookupKey.isEmpty()) {
                continue;
            }
            Integer state = (Integer) deviceData.getOrDefault("state", 0);

            // 先按 device_key 查找，找不到再按 device_id 查找（防止重复创建）
            IotDeviceDO existingDevice = deviceMapper.selectByDeviceKey(lookupKey);
            if (existingDevice == null && deviceId != null && !deviceId.isEmpty()) {
                existingDevice = deviceMapper.selectByDeviceId(deviceId);
            }

            IotDeviceDO device;
            if (existingDevice != null) {
                existingDevice.setNodeId(nodeId);
                if (deviceId != null) {
                    existingDevice.setDeviceId(deviceId);
                    existingDevice.setSerialNumber(deviceId);
                }
                String originalDeviceId = (String) deviceData.get("original_device_id");
                if (originalDeviceId != null) {
                    existingDevice.setOriginalDeviceId(originalDeviceId);
                }
                String parentDeviceId = (String) deviceData.get("parent_device_id");
                if (parentDeviceId != null) {
                    existingDevice.setParentDeviceId(parentDeviceId);
                }
                String macAddress = (String) deviceData.get("mac_address");
                if (macAddress != null) {
                    existingDevice.setMacAddress(macAddress);
                }
                Integer productCode = (Integer) deviceData.get("product_code");
                if (productCode != null) {
                    existingDevice.setProductCode(productCode.longValue());
                }
                Integer parentProductCode = (Integer) deviceData.get("parent_product_code");
                if (parentProductCode != null) {
                    existingDevice.setParentProductCode(parentProductCode.longValue());
                }
                String protocolInstanceCode = (String) deviceData.get("protocol_instance_code");
                if (protocolInstanceCode != null) {
                    existingDevice.setProtocolInstanceCode(protocolInstanceCode);
                }
                String connectionId = (String) deviceData.get("connection_id");
                if (connectionId != null) {
                    existingDevice.setConnectionId(connectionId);
                }
                String ip = (String) deviceData.get("ip");
                if (ip != null) {
                    existingDevice.setIp(ip);
                }
                String extraData = (String) deviceData.get("extra_data");
                if (extraData != null) {
                    existingDevice.setExtraData(extraData);
                }
                // 子设备新字段
                String deviceType = (String) deviceData.get("device_type");
                if (deviceType != null) {
                    existingDevice.setDeviceType(deviceType);
                }
                String deviceCategory = (String) deviceData.get("device_category");
                if (deviceCategory != null) {
                    existingDevice.setDeviceCategory(deviceCategory);
                }
                Integer deviceTypeRaw = (Integer) deviceData.get("device_type_raw");
                if (deviceTypeRaw != null) {
                    existingDevice.setDeviceTypeRaw(deviceTypeRaw);
                }
                String statusStr = (String) deviceData.get("status");
                if (statusStr != null) {
                    existingDevice.setStatus(statusStr);
                }
                // fault=true 时覆盖 status 为 "fault"
                Boolean fault = (Boolean) deviceData.get("fault");
                if (fault != null && fault) {
                    existingDevice.setStatus("fault");
                }
                String faultReason = (String) deviceData.get("fault_reason");
                if (faultReason != null) {
                    existingDevice.setFaultReason(faultReason);
                }
                existingDevice.setState(state);
                LocalDateTime now = LocalDateTime.now();
                if (state == 1) {
                    existingDevice.setOnlineTime(now);
                    existingDevice.setLastHeartbeat(now);
                } else {
                    existingDevice.setOfflineTime(now);
                }
                device = existingDevice;
            } else {
                device = new IotDeviceDO();
                device.setDeviceKey(deviceKey);
                device.setNodeId(nodeId);
                device.setDeviceId(deviceId);
                device.setSerialNumber(deviceId);
                device.setOriginalDeviceId((String) deviceData.get("original_device_id"));
                device.setParentDeviceId((String) deviceData.get("parent_device_id"));
                device.setMacAddress((String) deviceData.get("mac_address"));
                Integer productCode = (Integer) deviceData.get("product_code");
                if (productCode != null) {
                    device.setProductCode(productCode.longValue());
                }
                Integer parentProductCode = (Integer) deviceData.get("parent_product_code");
                if (parentProductCode != null) {
                    device.setParentProductCode(parentProductCode.longValue());
                }
                device.setProtocolInstanceCode((String) deviceData.get("protocol_instance_code"));
                device.setConnectionId((String) deviceData.get("connection_id"));
                device.setIp((String) deviceData.get("ip"));
                device.setExtraData((String) deviceData.get("extra_data"));
                // 子设备新字段
                device.setDeviceType((String) deviceData.get("device_type"));
                device.setDeviceCategory((String) deviceData.get("device_category"));
                Integer deviceTypeRaw = (Integer) deviceData.get("device_type_raw");
                if (deviceTypeRaw != null) {
                    device.setDeviceTypeRaw(deviceTypeRaw);
                }
                device.setStatus((String) deviceData.get("status"));
                // fault=true 时覆盖 status 为 "fault"
                Boolean fault = (Boolean) deviceData.get("fault");
                if (fault != null && fault) {
                    device.setStatus("fault");
                }
                device.setFaultReason((String) deviceData.get("fault_reason"));
                device.setState(state);
                LocalDateTime now = LocalDateTime.now();
                if (state == 1) {
                    device.setOnlineTime(now);
                    device.setLastHeartbeat(now);
                } else {
                    device.setOfflineTime(now);
                }
            }

            // 清理无效值后写入
            sanitizeDevice(device);

            if (existingDevice != null) {
                deviceMapper.updateById(device);
            } else {
                try {
                    deviceMapper.insert(device);
                } catch (DuplicateKeyException e) {
                    // 设备曾被逻辑删除（含本方法对账删除产生的软删行）：
                    // 恢复该行并写入最新同步状态
                    if (!restoreSoftDeletedDevice(device,
                            (String) deviceData.get("device_key"),
                            (String) deviceData.get("device_id"))) {
                        throw e;
                    }
                }
            }

            // 推送设备状态变更（仅状态有变化时推送）
            pushDeviceStatusChange(device);
        }

        // ===== 对账删除：边缘计算是设备数据的唯一真相源 =====
        // 本次 sync 上报列表之外的设备（该 nodeId 下的），说明已在边缘侧被删除/清理
        // （如幽灵分控器清理、旧传感器清理、手动删除），云端同步删除，保证与边缘完全一致。
        try {
            Set<String> syncedKeys = new HashSet<>();
            for (Map<String, Object> deviceData : devices) {
                String deviceKey = (String) deviceData.get("device_key");
                String deviceId = (String) deviceData.get("device_id");
                if (deviceKey != null && !deviceKey.isEmpty()) {
                    syncedKeys.add(deviceKey);
                }
                if (deviceId != null && !deviceId.isEmpty()) {
                    syncedKeys.add(deviceId);
                }
            }
            List<IotDeviceDO> nodeDevices = deviceMapper.selectList(IotDeviceDO::getNodeId, nodeId);
            int deletedCount = 0;
            for (IotDeviceDO nodeDevice : nodeDevices) {
                boolean exists = (nodeDevice.getDeviceKey() != null && syncedKeys.contains(nodeDevice.getDeviceKey()))
                        || (nodeDevice.getDeviceId() != null && syncedKeys.contains(nodeDevice.getDeviceId()));
                if (!exists) {
                    deviceMapper.deleteById(nodeDevice.getId());
                    deletedCount++;
                    log.info("设备对账删除 - nodeId: {}, deviceId: {}, deviceKey: {}（边缘侧已不存在）",
                            nodeId, nodeDevice.getDeviceId(), nodeDevice.getDeviceKey());
                }
            }
            if (deletedCount > 0) {
                log.info("设备对账删除完成 - nodeId: {}, 云端删除数量: {}, 边缘同步数量: {}", nodeId, deletedCount, devices.size());
            }
        } catch (Exception e) {
            // 对账删除失败不影响本次同步结果，下一轮周期对账会重试
            log.warn("设备对账删除失败 - nodeId: {}", nodeId, e);
        }

        log.info("批量同步设备完成 - nodeId: {}, 同步数量: {}", nodeId, devices.size());
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
        } catch (Exception e) {
            log.warn("解析时间失败: {}, error: {}", dateTimeStr, e.getMessage());
            return null;
        }
    }

    @Override
    public int updateDevicesOfflineByNodeId(String nodeId) {
        if (nodeId == null || nodeId.trim().isEmpty()) {
            return 0;
        }
        int count = deviceMapper.updateOfflineByNodeId(nodeId, LocalDateTime.now());
        log.info("批量更新节点下设备为离线 - nodeId: {}, 更新数量: {}", nodeId, count);
        return count;
    }

    @Override
    public int updateDevicesOfflineByProtocolInstanceCode(String protocolInstanceCode) {
        if (protocolInstanceCode == null || protocolInstanceCode.trim().isEmpty()) {
            return 0;
        }
        int count = deviceMapper.updateOfflineByProtocolInstanceCode(protocolInstanceCode, LocalDateTime.now());
        log.info("批量更新协议实例下设备为离线 - protocolInstanceCode: {}, 更新数量: {}", protocolInstanceCode, count);
        return count;
    }

    @Override
    public Map<Long, Long> getDeviceCountGroupByProductCode() {
        List<Map<String, Object>> results = deviceMapper.selectDeviceCountGroupByProductCode();
        Map<Long, Long> countMap = new java.util.HashMap<>();
        for (Map<String, Object> row : results) {
            Object productCodeObj = row.get("product_code");
            Object countObj = row.get("count");
            if (productCodeObj != null && countObj != null) {
                Long productCode = ((Number) productCodeObj).longValue();
                Long count = ((Number) countObj).longValue();
                countMap.put(productCode, count);
            }
        }
        return countMap;
    }
}
