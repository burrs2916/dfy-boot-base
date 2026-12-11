package cn.iocoder.dfy.module.iot.controller.admin.device.vo.log;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 设备日志 Response VO")
@Data
@ExcelIgnoreUnannotated
public class IotDeviceLogRespVO {

    @Schema(description = "日志编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29482")
    @ExcelProperty("日志编号")
    private String id;

    @Schema(description = "产品标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("产品标识")
    private String productKey;

    @Schema(description = "设备标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("设备标识")
    private String deviceKey;

    @Schema(description = "消息类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("消息类型")
    private String type;

    @Schema(description = "标识符", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("标识符")
    private String identifier;

    @Schema(description = "日志内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("日志内容")
    private String content;

    @Schema(description = "上报时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("上报时间")
    private LocalDateTime reportTime;

    @Schema(description = "记录时间戳", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("记录时间戳")
    private LocalDateTime ts;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}