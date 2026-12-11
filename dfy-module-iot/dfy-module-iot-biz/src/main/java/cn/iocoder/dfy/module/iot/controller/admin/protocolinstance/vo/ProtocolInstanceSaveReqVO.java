package cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护新增/修改 Request VO")
@Data
public class ProtocolInstanceSaveReqVO {

    @Schema(description = "协议实例ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2720")
    private Long id;

    @Schema(description = "协议定义CODE", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "协议定义CODE不能为空")
    private String protocolCode;

    @Schema(description = "协议解析器编码")
    private String parserCode;

    @Schema(description = "实例编码，建议格式: {protocol_code}-{transport}-{port}", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "实例编码，建议格式: {protocol_code}-{transport}-{port}不能为空")
    private String instanceCode;

    @Schema(description = "实例名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "实例名称不能为空")
    private String instanceName;


    @Schema(description = "期望状态：STOPPED/RUNNING", requiredMode = Schema.RequiredMode.REQUIRED)
    private String desiredState;

    @Schema(description = "运行状态：STOPPED/STARTING/RUNNING/STOPPING/ERROR", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "运行状态：STOPPED/STARTING/RUNNING/STOPPING/ERROR不能为空")
    private String runtimeState;

    @Schema(description = "控制指令版本号，用于并发控制", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "控制指令版本号，用于并发控制不能为空")
    private Long controlVersion;

    @Schema(description = "绑定地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "绑定地址不能为空")
    private String host;

    @Schema(description = "监听端口", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "监听端口不能为空")
    private Integer port;

    @Schema(description = "实例级配置（覆盖协议定义的default_config）")
    private Map<String, Object> config;

    @Schema(description = "Rust运行实例ID（如task_id/uuid）", example = "19499")
    private String runtimeId;

    @Schema(description = "最后心跳时间")
    private LocalDateTime lastHeartbeat;

    @Schema(description = "最近一次错误信息")
    private String lastError;

    @Schema(description = "错误次数累计", requiredMode = Schema.RequiredMode.REQUIRED, example = "916")
    private Integer errorCount;

    @Schema(description = "节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "ec-001")
    private String nodeId;


    @Schema(description = "是否允许该实例运行", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否允许该实例运行不能为空")
    private Boolean enabled;

    @Schema(description = "是否对前端展示", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否对前端展示不能为空")
    private Boolean visible;

    @Schema(description = "通信角色：SERVER / CLIENT / INTERNAL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "通信角色：SERVER / CLIENT / INTERNAL不能为空")
    private String role;

}