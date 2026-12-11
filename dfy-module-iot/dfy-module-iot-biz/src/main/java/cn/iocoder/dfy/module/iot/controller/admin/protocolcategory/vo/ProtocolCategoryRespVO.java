package cn.iocoder.dfy.module.iot.controller.admin.protocolcategory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 协议分类 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProtocolCategoryRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "13509")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "分类标识（如transport/application/industrial）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("分类标识（如transport/application/industrial）")
    private String code;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("分类名称")
    private String name;

    @Schema(description = "分类描述", example = "你猜")
    @ExcelProperty("分类描述")
    private String description;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "显示顺序（数值越小越靠前）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("显示顺序（数值越小越靠前）")
    private Integer sort;

    @Schema(description = "是否对前端可见：1-是，0-否", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否对前端可见：1-是，0-否")
    private Boolean visible;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "扩展字段（预留）")
    @ExcelProperty("扩展字段（预留）")
    private String ext;

}