package cn.iocoder.dfy.module.iot.controller.admin.thingmodel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 物模型功能 Response VO")
@Data
@ExcelIgnoreUnannotated
public class IotThingModelRespVO {

    @Schema(description = "物模型功能编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "5388")
    @ExcelProperty("物模型功能编号")
    private Long id;

    @Schema(description = "功能标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("功能标识")
    private String identifier;

    @Schema(description = "功能名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("功能名称")
    private String name;

    @Schema(description = "功能描述", example = "你猜")
    @ExcelProperty("功能描述")
    private String description;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2843")
    @ExcelProperty("产品ID")
    private Long productId;

    @Schema(description = "产品标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("产品标识")
    private String productKey;

    @Schema(description = "功能类型(1-属性 2-事件 3-服务)", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("功能类型(1-属性 2-事件 3-服务)")
    private Integer type;

    @Schema(description = "属性定义(JSON格式)")
    @ExcelProperty("属性定义(JSON格式)")
    private String property;

    @Schema(description = "事件定义(JSON格式)")
    @ExcelProperty("事件定义(JSON格式)")
    private String event;

    @Schema(description = "服务定义(JSON格式)")
    @ExcelProperty("服务定义(JSON格式)")
    private String service;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}