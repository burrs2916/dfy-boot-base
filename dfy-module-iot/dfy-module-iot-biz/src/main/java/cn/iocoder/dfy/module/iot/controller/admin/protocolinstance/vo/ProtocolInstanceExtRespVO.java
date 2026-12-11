package cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.Map;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.dfy.module.iot.controller.admin.protocolparser.vo.ProtocolParserRespVO;

@Schema(description = "管理后台 - 协议运行实例扩展 Response VO（包含协议定义和分类信息）")
@Data
@ExcelIgnoreUnannotated
public class ProtocolInstanceExtRespVO {

    @Schema(description = "协议实例ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2720")
    @ExcelProperty("协议实例ID")
    private Long id;

    @Schema(description = "协议定义CODE", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("协议定义CODE")
    private String protocolCode;

    @Schema(description = "协议解析器编码")
    @ExcelProperty("协议解析器编码")
    private String parserCode;

    @Schema(description = "协议解析器信息")
    @ExcelProperty("协议解析器信息")
    private ProtocolParserRespVO parser;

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

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("IP地址")
    private String host;

    @Schema(description = "端口", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("端口")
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

    @Schema(description = "运行环境（prod/test/dev）")
    @ExcelProperty("运行环境（prod/test/dev）")
    private String environment;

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

    @Schema(description = "协议名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "TCP协议")
    @ExcelProperty("协议名称")
    private String protocolName;

    @Schema(description = "所属协议分类CODE", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属协议分类CODE")
    private String categoryCode;

    @Schema(description = "传输类型：tcp/udp/http/ws", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("传输类型：tcp/udp/http/ws")
    private String transportType;

    @Schema(description = "默认协议配置模板（JSON）")
    @ExcelProperty("默认协议配置模板（JSON）")
    private String defaultConfig;

    @Schema(description = "是否允许配置参数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否允许配置参数")
    private Boolean configurable;

    @Schema(description = "协议分类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "传输协议")
    @ExcelProperty("协议分类名称")
    private String categoryName;

}