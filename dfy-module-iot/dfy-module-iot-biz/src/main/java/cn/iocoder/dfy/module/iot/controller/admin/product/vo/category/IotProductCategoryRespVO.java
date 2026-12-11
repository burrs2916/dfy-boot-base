package cn.iocoder.dfy.module.iot.controller.admin.product.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 产品分类 Response VO")
@Data
@ExcelIgnoreUnannotated
public class IotProductCategoryRespVO {

    @Schema(description = "分类 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "25878")
    @ExcelProperty("分类 ID")
    private Long id;

    @Schema(description = "父ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22370")
    @ExcelProperty("父ID")
    private Long parentId;

    @Schema(description = "是否有子节点", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否有子节点")
    private Boolean hasChild;

    @Schema(description = "分类名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("分类名字")
    private String name;

    @Schema(description = "分类排序")
    @ExcelProperty("分类排序")
    private Integer sort;

    @Schema(description = "分类状态(1开启 0关闭)", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("分类状态(1开启 0关闭)")
    private Integer status;

    @Schema(description = "分类描述", example = "你猜")
    @ExcelProperty("分类描述")
    private String description;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}