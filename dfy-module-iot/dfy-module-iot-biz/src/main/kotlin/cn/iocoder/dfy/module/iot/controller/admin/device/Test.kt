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
@RequestMapping("/iot/device/discovery-test")
class Test(
    private val deviceDiscoveryService: IotDeviceDiscoveryService
) {
    private val logger = LoggerFactory.getLogger(Test::class.java)

    @PostMapping("/passive-scan-test")
    suspend fun passiveScanDevices(@RequestBody @Valid request: IotScanRequestTest): CommonResult<Map<String, Any>> {
        try {
            val requestTimeout = request.timeout ?: 30000
            logger.info("开始被动扫描，参数: 端口范围=${request.portRange}, 协议=${request.protocol}, 超时=${requestTimeout}ms")

            // 显式指定设备列表类型
            val devices: List<IotDiscoveredDeviceVO> = withTimeoutOrNull(requestTimeout.toLong()) {
                deviceDiscoveryService.passiveScanDevices(
                    portRange = request.portRange,
                    protocol = request.protocol,
                    timeout = requestTimeout
                ).onEach { deviceVO: IotDiscoveredDeviceVO ->
                    logger.debug("收到设备数据: IP=${deviceVO.ip}, 状态=${deviceVO.status}")
                }.toList()
            } ?: emptyList()

            // 修复核心：对可空类型使用 as Any 转换
            val serverInfo: Map<String, Any> = mapOf(
                "ip" to InetAddress.getLocalHost().hostAddress,
                "port" to (request.portRange.split(",").firstOrNull()?.toIntOrNull() as Any),  // 强制转换
                "protocol" to request.protocol,
                "timeout" to requestTimeout,
                "deviceCount" to devices.size
            )

            // 响应数据映射
            val responseData: Map<String, Any> = mapOf(
                "devices" to devices,
                "serverInfo" to serverInfo
            )

            logger.info("被动扫描完成，共发现 ${devices.size} 台设备")
            return success(responseData)
        } catch (e: ServiceException) {
            logger.error("被动扫描设备失败: {}", e.message)
            throw e
        } catch (e: Exception) {
            logger.error("被动扫描设备发生未知错误", e)
            throw ServiceException(500, "扫描设备失败: ${e.message ?: "未知错误"}")
        }
    }
}

// 请求参数DTO
data class IotScanRequestTest(
    val portRange: String,
    val protocol: String,
    val timeout: Int? = null
)
