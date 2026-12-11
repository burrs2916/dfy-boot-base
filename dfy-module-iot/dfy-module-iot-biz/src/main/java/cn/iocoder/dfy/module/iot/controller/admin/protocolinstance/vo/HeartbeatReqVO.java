package cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;

@Schema(description = "管理后台 - 协议实例心跳更新 Request VO")
@Data
public class HeartbeatReqVO {

    @Schema(description = "实例编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "mqtt-tcp-1883")
    @NotBlank(message = "实例编码不能为空")
    private String instanceCode;

    @Schema(description = "运行实例ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "mqtt-xxx-uuid")
    @NotBlank(message = "运行实例ID不能为空")
    private String runtimeId;

    @Schema(description = "最后心跳时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-01-10T02:28:12.971Z")
    @NotNull(message = "最后心跳时间不能为空")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant lastHeartbeat;

    @Schema(description = "运行状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "RUNNING")
    @NotBlank(message = "运行状态不能为空")
    private String runtimeState;

    @Schema(description = "租户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "tenant-123")
    @NotBlank(message = "租户ID不能为空")
    private String tenantId;
}