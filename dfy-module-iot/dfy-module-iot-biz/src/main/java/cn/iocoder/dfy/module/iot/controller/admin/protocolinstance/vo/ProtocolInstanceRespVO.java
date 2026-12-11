package cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProtocolInstanceRespVO {

    @Schema(description = "协议实例ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2720")
    @ExcelProperty("协议实例ID")
    private Long id;

    @Schema(description = "协议定义CODE", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("协议定义CODE")
    private String protocolCode;

    @Schema(description = "协议解析器编码")
    @ExcelProperty("协议解析器编码")
    private String parserCode;

    @Schema(description = "实例编码，建议格式: {protocol_code}-{transport}-{port}", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("实例编码，建议格式: {protocol_code}-{transport}-{port}")
    private String instanceCode;

    @Schema(description = "实例名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("实例名称")
    private String instanceName;

    @Schema(description = "期望状态：STOPPED/RUNNING", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("期望状态：STOPPED/RUNNING")
    private String desiredState;

    @Schema(description = "运行状态：STOPPED/STARTING/RUNNING/STOPPING/ERROR", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("运行状态：STOPPED/STARTING/RUNNING/STOPPING/ERROR")
    private String runtimeState;

    @Schema(description = "控制指令版本号，用于并发控制", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("控制指令版本号，用于并发控制")
    private Long controlVersion;

    @Schema(description = "绑定地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("绑定地址")
    private String host;

    @Schema(description = "监听端口", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("监听端口")
    private Integer port;

    @Schema(description = "实例级配置（覆盖协议定义的default_config）")
    @ExcelProperty("实例级配置（覆盖协议定义的default_config）")
    private Map<String, Object> config;

    @Schema(description = "Rust运行实例ID（如task_id/uuid）", example = "19499")
    @ExcelProperty("Rust运行实例ID（如task_id/uuid）")
    private String runtimeId;

    @Schema(description = "最后心跳时间")
    @ExcelProperty("最后心跳时间")
    private LocalDateTime lastHeartbeat;

    @Schema(description = "最近一次错误信息")
    @ExcelProperty("最近一次错误信息")
    private String lastError;

    @Schema(description = "错误次数累计", requiredMode = Schema.RequiredMode.REQUIRED, example = "916")
    @ExcelProperty("错误次数累计")
    private Integer errorCount;

    @Schema(description = "节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "ec-001")
    @ExcelProperty("节点ID")
    private String nodeId;

    @Schema(description = "是否允许该实例运行", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否允许该实例运行")
    private Boolean enabled;

    @Schema(description = "是否对前端展示", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否对前端展示")
    private Boolean visible;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "通信角色：SERVER / CLIENT / INTERNAL", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("通信角色：SERVER / CLIENT / INTERNAL")
    private String role;

}