package cn.iocoder.dfy.module.iot.controller.admin.protocolcategory.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.dfy.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 协议分类分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProtocolCategoryPageReqVO extends PageParam {

    @Schema(description = "分类标识（如transport/application/industrial）")
    private String code;

    @Schema(description = "分类名称", example = "李四")
    private String name;

    @Schema(description = "分类描述", example = "你猜")
    private String description;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "显示顺序（数值越小越靠前）")
    private Integer sort;

    @Schema(description = "是否对前端可见：1-是，0-否")
    private Boolean visible;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "扩展字段（预留）")
    private String ext;

}