package cn.iocoder.dfy.module.iot.controller.admin.device.vo.group;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.dfy.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 设备分组分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class IotDeviceGroupPageReqVO extends PageParam {

    @Schema(description = "分组名字", example = "赵六")
    private String name;

    @Schema(description = "分组状态", example = "1")
    private Integer status;

    @Schema(description = "分组描述", example = "随便")
    private String description;

    @Schema(description = "设备数量", example = "30282")
    private Long deviceCount;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}