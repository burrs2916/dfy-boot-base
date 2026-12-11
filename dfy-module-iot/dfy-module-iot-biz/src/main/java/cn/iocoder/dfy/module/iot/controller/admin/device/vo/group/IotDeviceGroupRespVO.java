package cn.iocoder.dfy.module.iot.controller.admin.device.vo.group;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 设备分组 Response VO")
@Data
@ExcelIgnoreUnannotated
public class IotDeviceGroupRespVO {

    @Schema(description = "分组 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31324")
    @ExcelProperty("分组 ID")
    private Long id;

    @Schema(description = "分组名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("分组名字")
    private String name;

    @Schema(description = "分组状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("分组状态")
    private Integer status;

    @Schema(description = "分组描述", example = "随便")
    @ExcelProperty("分组描述")
    private String description;

    @Schema(description = "设备数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "30282")
    @ExcelProperty("设备数量")
    private Long deviceCount;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}