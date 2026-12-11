package cn.iocoder.dfy.module.iot.job

import cn.iocoder.dfy.framework.quartz.core.handler.JobHandler
import cn.iocoder.dfy.framework.tenant.core.job.TenantJob
import cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo.ProtocolInstanceListReqVO
import cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo.ProtocolInstanceUpdateReqKtVO
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance.ProtocolInstanceKtDO
import cn.iocoder.dfy.module.iot.service.protocolinstance.ProtocolInstanceService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import javax.annotation.Resource

/**
 * 检查心跳超时实例并更新状态
 */
@Component
class CheckHeartbeatTimeoutJob : JobHandler {

    @Resource
    private lateinit var protocolInstanceService: ProtocolInstanceService

    companion object {
        private const val HEARTBEAT_TIMEOUT_SECONDS: Long = 30L
        const val RUNTIME_STATE_RUNNING = "RUNNING"
        const val RUNTIME_STATE_STOPPED = "STOPPED"
    }

    private val log = LoggerFactory.getLogger(CheckHeartbeatTimeoutJob::class.java)

    @TenantJob
    override fun execute(param: String?): String? {
        // 1. 获取所有协议实例
        val reqVO = ProtocolInstanceListReqVO()
        val resultList = protocolInstanceService.getProtocolInstanceList(reqVO)
        if (resultList.isEmpty()) {
            return "没有协议实例需要检测"
        }

        // 2. 筛选 RUNNING 状态且心跳超时的实例
        val now = LocalDateTime.now()
        val timeoutThreshold = now.minusSeconds(HEARTBEAT_TIMEOUT_SECONDS)
        val timeoutInstances = resultList.filter { instance ->
            (instance.runtimeState == RUNTIME_STATE_RUNNING) &&
                    (instance.lastHeartbeat?.isBefore(timeoutThreshold) ?: false)
        }

        if (timeoutInstances.isEmpty()) {
            return "没有发现心跳超时的实例"
        }

        // 3. 批量更新超时实例的状态为 STOPPED
        var successCount = 0
        var failCount = 0

        timeoutInstances.forEach { instance ->
            try {
                val updateReqVO = ProtocolInstanceUpdateReqKtVO(
                    id = instance.id,
                    runtimeState = RUNTIME_STATE_STOPPED
                )
                protocolInstanceService.updateRuntimeState(updateReqVO)
                successCount++
            } catch (e: Exception) {
                failCount++
                log.error("更新实例状态失败，id={}", instance.id, e)
            }
        }

        val message = "心跳超时检测完成，成功更新 $successCount 个实例，失败 $failCount 个"
        log.info(message)
        return message
    }
}