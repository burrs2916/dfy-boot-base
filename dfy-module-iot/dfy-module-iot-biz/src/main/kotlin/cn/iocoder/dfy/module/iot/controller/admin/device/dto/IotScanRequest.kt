package cn.iocoder.dfy.module.iot.controller.admin.device.dto

import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Positive
import javax.validation.constraints.Max

/**
 * 网络扫描请求DTO
 * 包含设备扫描的参数，用于接收前端传递的IP范围、端口范围等扫描配置信息
 *
 * @author lwc
 * @date 2025-07-30
 */
@Schema(description = "管理后台 - 网络设备扫描请求参数")
data class IotScanRequest(
    /**
     * IP范围，CIDR表示法（例如"192.168.1.0/24"）或单个IP
     */
    @Schema(
        description = "IP范围，支持CIDR格式（如192.168.1.0/24）或单个IP（如192.168.1.100）",
        example = "192.168.1.0/24",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    val ipRange: String? = null,

    /**
     * 端口范围（例如"8080-8090"）或单个端口
     */
    @Schema(
        description = "端口范围，支持连续范围（如8080-8090）或单个端口（如502）",
        example = "502-505",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "端口范围不能为空")
    val portRange: String,

    /**
     * 连接超时（毫秒）
     */
    @Schema(
        description = "连接超时时间（毫秒），默认3000毫秒，范围1000-10000",
        example = "3000",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    @Positive(message = "超时时间必须为正整数")
    @Max(value = 30000, message = "超时时间不能超过30000毫秒")
    val timeout: Int = 3000,

    /**
     * 设备地址（可选）
     */
    @Schema(
        description = "设备地址（可选）",
        example = "device.example.com",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    val address: String? = null,

    /**
     * 扫描协议
     */
    @Schema(
        description = "扫描协议（如TCP、UDP）",
        example = "TCP",
        requiredMode = Schema.RequiredMode.REQUIRED,
        allowableValues = ["TCP", "UDP"]
    )
    @NotBlank(message = "扫描协议不能为空")
    val protocol: String,

    /**
     * 扫描模式（主动/被动）
     */
    @Schema(
        description = "扫描模式（主动/被动）",
        example = "ACTIVE",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED,
        allowableValues = ["ACTIVE", "PASSIVE"]
    )
    val scanMode: String = "ACTIVE",

    /**
     * 扫描线程数
     */
    @Schema(
        description = "扫描线程数，默认10，范围1-50",
        example = "10",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    @Positive(message = "线程数必须为正整数")
    @Max(value = 50, message = "线程数不能超过50")
    val threads: Int = 10,

    /**
     * 重试次数
     */
    @Schema(
        description = "重试次数，默认2，范围0-5",
        example = "2",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    @Max(value = 5, message = "重试次数不能超过5")
    val retryCount: Int = 2,

    /**
     * 扫描速度（LOW/MEDIUM/HIGH）
     */
    @Schema(
        description = "扫描速度（LOW/MEDIUM/HIGH）",
        example = "MEDIUM",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED,
        allowableValues = ["LOW", "MEDIUM", "HIGH"]
    )
    val scanSpeed: String = "MEDIUM",

    /**
     * 是否自动检测协议
     */
    @Schema(
        description = "是否自动检测协议",
        example = "false",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    val detectProtocol: Boolean = false
)