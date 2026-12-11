package cn.iocoder.dfy.module.iot.controller.admin.thingmodel.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import static cn.iocoder.dfy.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 物模型功能分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class IotThingModelPageReqVO extends PageParam {

    @Schema(description = "功能标识")
    private String identifier;

    @Schema(description = "功能名称", example = "张三")
    private String name;

    @Schema(description = "功能描述", example = "你猜")
    private String description;

    @Schema(description = "产品ID", example = "2843")
    private Long productId;

    @Schema(description = "产品标识")
    private String productKey;

    @Schema(description = "功能类型(1-属性 2-事件 3-服务)", example = "2")
    private Integer type;

    @Schema(description = "属性定义(JSON格式)")
    private String property;

    @Schema(description = "事件定义(JSON格式)")
    private String event;

    @Schema(description = "服务定义(JSON格式)")
    private String service;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}