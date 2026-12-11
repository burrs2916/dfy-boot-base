package cn.iocoder.dfy.module.iot.controller.admin.protocoldefinition.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 协议定义 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProtocolDefinitionRespVO {

    @Schema(description = "协议定义ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11815")
    @ExcelProperty("协议定义ID")
    private Long id;

    @Schema(description = "协议唯一标识，如 tcp/mqtt/http", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("协议唯一标识，如 tcp/mqtt/http")
    private String code;

    @Schema(description = "协议名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "lwc")
    @ExcelProperty("协议名称")
    private String name;

    @Schema(description = "所属协议分类CODE", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属协议分类CODE")
    private String categoryCode;

    @Schema(description = "是否在系统中启用（系统级）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否在系统中启用（系统级）")
    private Boolean enabled;

    @Schema(description = "是否对前端可见", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否对前端可见")
    private Boolean visible;

    @Schema(description = "是否允许配置参数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否允许配置参数")
    private Boolean configurable;

    @Schema(description = "默认监听端口（可为空）")
    @ExcelProperty("默认监听端口（可为空）")
    private Integer defaultPort;

    @Schema(description = "默认协议配置模板（JSON）")
    @ExcelProperty("默认协议配置模板（JSON）")
    private String defaultConfig;

    @Schema(description = "传输类型：tcp/udp/http/ws", example = "2")
    @ExcelProperty("传输类型：tcp/udp/http/ws")
    private String transportType;

    @Schema(description = "协议描述", example = "你猜")
    @ExcelProperty("协议描述")
    private String description;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}