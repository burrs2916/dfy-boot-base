package cn.iocoder.dfy.module.iot.controller.admin.protocolcategory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 协议分类新增/修改 Request VO")
@Data
public class ProtocolCategorySaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "13509")
    private Long id;

    @Schema(description = "分类标识（如transport/application/industrial）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "分类标识（如transport/application/industrial）不能为空")
    private String code;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "分类名称不能为空")
    private String name;

    @Schema(description = "分类描述", example = "你猜")
    private String description;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "显示顺序（数值越小越靠前）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "显示顺序（数值越小越靠前）不能为空")
    private Integer sort;

    @Schema(description = "是否对前端可见：1-是，0-否", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否对前端可见：1-是，0-否不能为空")
    private Boolean visible;

    @Schema(description = "扩展字段（预留）")
    private String ext;

}