package cn.iocoder.dfy.module.iot.controller.admin.product.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.*;

@Schema(description = "管理后台 - 产品分类新增/修改 Request VO")
@Data
public class IotProductCategorySaveReqVO {

    @Schema(description = "分类 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "25878")
    private Long id;

    @Schema(description = "父ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22370")
    @NotNull(message = "父ID不能为空")
    private Long parentId;

    @Schema(description = "是否有子节点", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean hasChild;

    @Schema(description = "分类名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "分类名字不能为空")
    private String name;

    @Schema(description = "分类排序")
    private Integer sort;

    @Schema(description = "分类状态(1开启 0关闭)", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "分类状态(1开启 0关闭)不能为空")
    private Integer status;

    @Schema(description = "分类描述", example = "你猜")
    private String description;

}