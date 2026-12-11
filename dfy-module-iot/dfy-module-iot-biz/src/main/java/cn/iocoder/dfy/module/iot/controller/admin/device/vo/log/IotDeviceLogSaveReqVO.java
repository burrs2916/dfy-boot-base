package cn.iocoder.dfy.module.iot.controller.admin.device.vo.log;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 设备日志新增/修改 Request VO")
@Data
public class IotDeviceLogSaveReqVO {

    @Schema(description = "日志编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29482")
    private String id;

    @Schema(description = "产品标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "产品标识不能为空")
    private String productKey;

    @Schema(description = "设备标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "设备标识不能为空")
    private String deviceKey;

    @Schema(description = "消息类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "消息类型不能为空")
    private String type;

    @Schema(description = "标识符", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "标识符不能为空")
    private String identifier;

    @Schema(description = "日志内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "日志内容不能为空")
    private String content;

    @Schema(description = "上报时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "上报时间不能为空")
    private LocalDateTime reportTime;

    @Schema(description = "记录时间戳", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "记录时间戳不能为空")
    private LocalDateTime ts;

}