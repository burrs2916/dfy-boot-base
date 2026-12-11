package cn.iocoder.dfy.module.iot.controller.admin.device

import cn.iocoder.dfy.framework.common.exception.ServiceException
import cn.iocoder.dfy.framework.common.pojo.CommonResult
import cn.iocoder.dfy.framework.common.pojo.CommonResult.success
import cn.iocoder.dfy.module.iot.api.device.vo.IotDiscoveredDeviceVO
import cn.iocoder.dfy.module.iot.controller.admin.device.dto.IotScanRequest
import cn.iocoder.dfy.module.iot.service.device.IotDeviceDiscoveryService
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withTimeoutOrNull
import org.slf4j.LoggerFactory
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.InetAddress
import javax.validation.Valid

@Tag(name = "管理后台 - IoT设备发现")
@RestController
@RequestMapping("/iot/device/discovery")
class IotDeviceDiscoveryController(
    private val deviceDiscoveryService: IotDeviceDiscoveryService
) {
    private val logger = LoggerFactory.getLogger(IotDeviceDiscoveryController::class.java)

    @PostMapping("/passive-scan")
    suspend fun passiveScanDevices(@RequestBody @Valid request: IotScanRequest): CommonResult<Map<String, Any>>? {
            val requestTimeout = request.timeout ?: 30000
            logger.info("开始被动扫描，参数: 端口范围=${request.portRange}, 协议=${request.protocol}, 超时=${requestTimeout}ms")

        // 2. 调用服务层获取设备数据
        val devices: List<IotDiscoveredDeviceVO> = withTimeoutOrNull(requestTimeout.toLong()) {
            // 调用服务层的扫描方法并转换为列表
            deviceDiscoveryService.passiveScanDevices(
                portRange = request.portRange,
                protocol = request.protocol,
                timeout = requestTimeout
            ).toList()
        } ?: emptyList()


        // 2. 返回基础响应
        return success(mapOf(
            "devices" to devices,
            "deviceCount" to devices.size
        ))

}
}


