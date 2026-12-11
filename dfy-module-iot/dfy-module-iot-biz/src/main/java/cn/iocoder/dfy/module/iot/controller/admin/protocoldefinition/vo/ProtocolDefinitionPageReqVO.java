package cn.iocoder.dfy.module.iot.controller.admin.protocoldefinition.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.dfy.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 协议定义分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProtocolDefinitionPageReqVO extends PageParam {

    @Schema(description = "协议唯一标识，如 tcp/mqtt/http")
    private String code;

    @Schema(description = "协议名称", example = "lwc")
    private String name;

    @Schema(description = "所属协议分类CODE")
    private String categoryCode;

    @Schema(description = "是否在系统中启用（系统级）")
    private Boolean enabled;

    @Schema(description = "是否对前端可见")
    private Boolean visible;

    @Schema(description = "是否允许配置参数")
    private Boolean configurable;

    @Schema(description = "默认监听端口（可为空）")
    private Integer defaultPort;

    @Schema(description = "默认协议配置模板（JSON）")
    private String defaultConfig;

    @Schema(description = "传输类型：tcp/udp/http/ws", example = "2")
    private String transportType;

    @Schema(description = "协议描述", example = "你猜")
    private String description;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}