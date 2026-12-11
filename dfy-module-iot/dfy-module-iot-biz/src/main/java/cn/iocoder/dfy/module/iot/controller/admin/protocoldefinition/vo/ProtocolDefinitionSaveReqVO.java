package cn.iocoder.dfy.module.iot.controller.admin.protocoldefinition.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 协议定义新增/修改 Request VO")
@Data
public class ProtocolDefinitionSaveReqVO {

    @Schema(description = "协议定义ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11815")
    private Long id;

    @Schema(description = "协议唯一标识，如 tcp/mqtt/http", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "协议唯一标识，如 tcp/mqtt/http不能为空")
    private String code;

    @Schema(description = "协议名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "lwc")
    @NotEmpty(message = "协议名称不能为空")
    private String name;

    @Schema(description = "所属协议分类CODE", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "所属协议分类CODE不能为空")
    private String categoryCode;

    @Schema(description = "是否在系统中启用（系统级）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否在系统中启用（系统级）不能为空")
    private Boolean enabled;

    @Schema(description = "是否对前端可见", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否对前端可见不能为空")
    private Boolean visible;

    @Schema(description = "是否允许配置参数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否允许配置参数不能为空")
    private Boolean configurable;

    @Schema(description = "默认监听端口（可为空）")
    private Integer defaultPort;

    @Schema(description = "默认协议配置模板（JSON）")
    private String defaultConfig;

    @Schema(description = "传输类型：tcp/udp/http/ws", example = "2")
    private String transportType;

    @Schema(description = "协议描述", example = "你猜")
    private String description;

}