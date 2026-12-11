package cn.iocoder.dfy.module.iot.service.message;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.dfy.framework.common.util.json.JsonUtils;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceLogDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDevicePropertyDO;
import cn.iocoder.dfy.module.iot.dal.mysql.device.IotDeviceLogMapper;
import cn.iocoder.dfy.module.iot.dal.mysql.device.IotDeviceMapper;
import cn.iocoder.dfy.module.iot.dal.redis.device.DevicePropertyRedisDAO;
import cn.iocoder.dfy.module.iot.dal.redis.device.DeviceReportTimeRedisDAO;
import cn.iocoder.dfy.module.iot.mq.message.IotDeviceMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * IoT 设备消息处理 Service 实现类
 *
 * @author dfy
 */
@Service
@Validated
@Slf4j
public class IotDeviceMessageServiceImpl implements IotDeviceMessageService {

    @Resource
    private IotDeviceLogMapper deviceLogMapper;
    @Resource
    private DevicePropertyRedisDAO devicePropertyRedisDAO;
    @Resource
    private DeviceReportTimeRedisDAO deviceReportTimeRedisDAO;
    @Resource
    private IotDeviceMapper deviceMapper;

    /** 属性上报：type + identifier 同时命中才视为属性上报 */
    private static final String TYPE_PROPERTY = "property";
    private static final String IDENTIFIER_REPORT = "report";

    @Override
    public void processMessage(IotDeviceMessage message) {
        if (message == null || StrUtil.isBlank(message.getDeviceKey())) {
            log.warn("[processMessage] 忽略空消息或 deviceKey 缺失");
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reportTime = message.getReportTime() != null ? message.getReportTime() : now;

        // 1) 统一落库 iot_device_log（上行/下行按 identifier 在统计侧分类）
        IotDeviceLogDO logDO = new IotDeviceLogDO();
        logDO.setId(IdUtil.fastUUID());
        logDO.setProductKey(message.getProductKey());
        logDO.setDeviceKey(message.getDeviceKey());
        logDO.setType(message.getType());
        logDO.setIdentifier(message.getIdentifier());
        logDO.setContent(JsonUtils.toJsonString(message));
        logDO.setReportTime(reportTime);
        logDO.setTs(reportTime);
        deviceLogMapper.insert(logDO);

        // 2) 属性上报：写 Redis 最新值 + 上报时间 + 刷新心跳（无 TDengine）
        if (isPropertyReport(message)) {
            persistPropertyReport(message, reportTime);
        }
    }

    private boolean isPropertyReport(IotDeviceMessage message) {
        return TYPE_PROPERTY.equals(message.getType())
                && IDENTIFIER_REPORT.equals(message.getIdentifier());
    }

    @SuppressWarnings("unchecked")
    private void persistPropertyReport(IotDeviceMessage message, LocalDateTime reportTime) {
        Map<String, Object> properties = toPropertyMap(message.getData());
        if (CollUtil.isEmpty(properties)) {
            return;
        }
        Map<String, IotDevicePropertyDO> latest = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            latest.put(entry.getKey(), IotDevicePropertyDO.builder()
                    .value(entry.getValue())
                    .updateTime(reportTime)
                    .build());
        }
        try {
            devicePropertyRedisDAO.putAll(message.getDeviceKey(), latest);
            deviceReportTimeRedisDAO.update(message.getDeviceKey(), reportTime);
            // 刷新心跳，避免心跳超时离线检测误杀仍在上报的设备
            deviceMapper.updateLastHeartbeatByDeviceKey(message.getDeviceKey(), reportTime);
        } catch (Exception e) {
            log.warn("[persistPropertyReport] 写 Redis/心跳失败 deviceKey={}", message.getDeviceKey(), e);
        }
    }

    /**
     * 从消息 data 中提取属性 Map。
     * 兼容两种常见结构：直接是属性 Map，或嵌套在 {@code properties} 字段下。
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> toPropertyMap(Object data) {
        if (!(data instanceof Map)) {
            return Collections.emptyMap();
        }
        Map<String, Object> map = (Map<String, Object>) data;
        Object props = map.get("properties");
        if (props instanceof Map) {
            return (Map<String, Object>) props;
        }
        return map;
    }

}
