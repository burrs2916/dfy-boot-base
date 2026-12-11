package cn.iocoder.dfy.module.iot.job

import cn.iocoder.dfy.framework.quartz.core.handler.JobHandler
import cn.iocoder.dfy.framework.tenant.core.job.TenantJob
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceDO
import cn.iocoder.dfy.module.iot.dal.mysql.device.IotDeviceMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import javax.annotation.Resource

/**
 * 检查设备心跳超时并更新状态
 *
 * 兜底机制：当 MQTT 消息丢失时，通过心跳超时检测将设备标记为离线。
 * 主控器心跳间隔 15 秒，edge-conductor 实时状态监控间隔 60 秒，
 * 因此设备心跳超时阈值设为 120 秒（2 分钟）。
 *
 * 处理逻辑：
 * 1. 查询所有在线（state=1）且 lastHeartbeat 超过阈值的设备
 * 2. 主控器超时 → 标记为离线，同时将其所有子设备也标记为离线
 * 3. 子设备超时（但主控器在线） → 仅标记该子设备为离线
 */
@Component
class CheckDeviceHeartbeatTimeoutJob : JobHandler {

    @Resource
    private lateinit var deviceMapper: IotDeviceMapper

    companion object {
        /** 设备心跳超时阈值（秒）：120秒 = 2分钟 */
        private const val DEVICE_HEARTBEAT_TIMEOUT_SECONDS: Long = 120L
    }

    private val log = LoggerFactory.getLogger(CheckDeviceHeartbeatTimeoutJob::class.java)

    @TenantJob
    override fun execute(param: String?): String? {
        val now = LocalDateTime.now()
        val timeoutThreshold = now.minusSeconds(DEVICE_HEARTBEAT_TIMEOUT_SECONDS)

        // 1. 查询在线且心跳超时的设备
        val timeoutDevices = deviceMapper.selectOnlineDevicesWithHeartbeatBefore(timeoutThreshold)
        if (timeoutDevices.isEmpty()) {
            return "没有发现心跳超时的设备"
        }

        log.info("发现 {} 个心跳超时的设备", timeoutDevices.size)

        var mainOfflineCount = 0
        var subOfflineCount = 0
        var failCount = 0

        // 2. 分类处理
        for (device in timeoutDevices) {
            try {
                val isMainController = device.parentDeviceId == null || device.parentDeviceId.isEmpty()

                // 标记设备为离线
                device.state = 0
                device.status = "offline"
                device.offlineTime = now
                deviceMapper.updateById(device)

                if (isMainController) {
                    // 主控器超时：递归联动将其所有子设备（分控器+传感器）也标记为离线
                    val subCount = deviceMapper.updateAllSubDevicesOfflineByParentDeviceId(
                        device.deviceId, now
                    )
                    mainOfflineCount++
                    subOfflineCount += subCount
                    log.info("主控器心跳超时离线: deviceId={}, 联动子设备离线: {}个", device.deviceId, subCount)
                } else {
                    subOfflineCount++
                    log.info("子设备心跳超时离线: deviceId={}, parentDeviceId={}", device.deviceId, device.parentDeviceId)
                }
            } catch (e: Exception) {
                failCount++
                log.error("更新设备离线状态失败: deviceId={}", device.deviceId, e)
            }
        }

        val message = "设备心跳超时检测完成: 主控器离线 $mainOfflineCount 个, 子设备离线 $subOfflineCount 个, 失败 $failCount 个"
        log.info(message)
        return message
    }
}
