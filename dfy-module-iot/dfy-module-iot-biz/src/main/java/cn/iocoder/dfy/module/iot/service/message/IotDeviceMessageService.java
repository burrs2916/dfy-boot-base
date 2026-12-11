package cn.iocoder.dfy.module.iot.service.message;

import cn.iocoder.dfy.module.iot.mq.message.IotDeviceMessage;

/**
 * IoT 设备消息处理 Service
 *
 * <p>作为设备消息的统一入口：把来自 MQTT / 规则数据桥 / 未来其他接入点的 {@link IotDeviceMessage}
 * 收敛到一处处理。当前职责：
 * <ol>
 *     <li>落库 {@code iot_device_log}（type / identifier / content / reportTime / ts），供首页消息趋势统计；
 *         上行/下行按 identifier 在统计查询侧分类，这里只存原始字符串。</li>
 *     <li>属性上报（type=property & identifier=report）额外写 Redis 最新值
 *         （{@code DevicePropertyRedisDAO}）+ 上报时间（{@code DeviceReportTimeRedisDAO}）+ 刷新设备心跳；
 *         不写 TDengine（按业务决策已剔除）。</li>
 * </ol>
 *
 * <p>tenant_id 由调用方 {@code TenantUtils.execute} 上下文自动注入，本服务不再处理。
 *
 * @author dfy
 */
public interface IotDeviceMessageService {

    /**
     * 处理一条设备消息
     *
     * @param message 设备消息（deviceKey 必填，缺失则直接忽略）
     */
    void processMessage(IotDeviceMessage message);

}
