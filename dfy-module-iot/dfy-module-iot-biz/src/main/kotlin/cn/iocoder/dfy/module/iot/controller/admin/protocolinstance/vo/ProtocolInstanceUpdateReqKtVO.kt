package cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo

import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.NotEmpty
import javax.validation.constraints.NotNull
import java.time.LocalDateTime

@Schema(description = "管理后台 - 协议运行实例表 - Kotlin版本更新请求VO")
data class ProtocolInstanceUpdateReqKtVO(

    @Schema(description = "协议实例ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2720")
    var id: Long? = null,

    @Schema(description = "协议定义CODE", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotEmpty(message = "协议定义CODE不能为空")
    var protocolCode: String? = null,

    @Schema(description = "实例编码，建议格式: {protocol_code}-{transport}-{port}", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotEmpty(message = "实例编码，建议格式: {protocol_code}-{transport}-{port}不能为空")
    var instanceCode: String? = null,

    @Schema(description = "实例名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @field:NotEmpty(message = "实例名称不能为空")
    var instanceName: String? = null,

    @Schema(description = "期望状态：STOPPED/RUNNING", requiredMode = Schema.RequiredMode.REQUIRED)
    var desiredState: String? = null,

    @Schema(description = "运行状态：STOPPED/STARTING/RUNNING/STOPPING/ERROR", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotEmpty(message = "运行状态：STOPPED/STARTING/RUNNING/STOPPING/ERROR不能为空")
    var runtimeState: String? = null,

    @Schema(description = "控制指令版本号，用于并发控制", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotNull(message = "控制指令版本号，用于并发控制不能为空")
    var controlVersion: Long? = null,

    @Schema(description = "绑定地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotEmpty(message = "绑定地址不能为空")
    var host: String? = null,

    @Schema(description = "监听端口", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotNull(message = "监听端口不能为空")
    var port: Int? = null,

    @Schema(description = "实例级配置（覆盖协议定义的default_config）")
    var config: String? = null,

    @Schema(description = "Rust运行实例ID（如task_id/uuid）", example = "19499")
    var runtimeId: String? = null,

    @Schema(description = "最后心跳时间")
    var lastHeartbeat: LocalDateTime? = null,

    @Schema(description = "最近一次错误信息")
    var lastError: String? = null,

    @Schema(description = "错误次数累计", requiredMode = Schema.RequiredMode.REQUIRED, example = "916")
    var errorCount: Int? = null,

    @Schema(description = "节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "ec-001")
    var nodeId: String? = null,

    @Schema(description = "是否允许该实例运行", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotNull(message = "是否允许该实例运行不能为空")
    var enabled: Boolean? = null,

    @Schema(description = "是否对前端展示", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotNull(message = "是否对前端展示不能为空")
    var visible: Boolean? = null,

    @Schema(description = "通信角色：SERVER / CLIENT / INTERNAL", requiredMode = Schema.RequiredMode.REQUIRED)
    @field:NotEmpty(message = "通信角色：SERVER / CLIENT / INTERNAL不能为空")
    var role: String? = null
)