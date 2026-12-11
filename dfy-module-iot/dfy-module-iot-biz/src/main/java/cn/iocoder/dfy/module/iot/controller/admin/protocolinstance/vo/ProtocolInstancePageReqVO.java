package cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.dfy.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProtocolInstancePageReqVO extends PageParam {

    @Schema(description = "协议定义CODE")
    private String protocolCode;

    @Schema(description = "协议解析器编码")
    private String parserCode;

    @Schema(description = "实例编码，建议格式: {protocol_code}-{transport}-{port}")
    private String instanceCode;

    @Schema(description = "实例名称", example = "张三")
    private String instanceName;

    @Schema(description = "期望状态：STOPPED/RUNNING")
    private String desiredState;

    @Schema(description = "运行状态：STOPPED/STARTING/RUNNING/STOPPING/ERROR")
    private String runtimeState;

    @Schema(description = "控制指令版本号，用于并发控制")
    private Long controlVersion;

    @Schema(description = "绑定地址")
    private String host;

    @Schema(description = "监听端口")
    private Integer port;

    @Schema(description = "实例级配置（覆盖协议定义的default_config）")
    private String config;

    @Schema(description = "Rust运行实例ID（如task_id/uuid）", example = "19499")
    private String runtimeId;

    @Schema(description = "最后心跳时间")
    private LocalDateTime lastHeartbeat;

    @Schema(description = "最近一次错误信息")
    private String lastError;

    @Schema(description = "错误次数累计", example = "916")
    private Integer errorCount;

    @Schema(description = "节点ID", example = "ec-001")
    private String nodeId;

    @Schema(description = "是否允许该实例运行")
    private Boolean enabled;

    @Schema(description = "是否对前端展示")
    private Boolean visible;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "通信角色：SERVER / CLIENT / INTERNAL")
    private String role;

}