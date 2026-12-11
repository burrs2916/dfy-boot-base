package cn.iocoder.dfy.module.iot.controller.admin.device.vo.device;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - IoT设备批量更新分组 Request VO")
@Data
public class IotDeviceUpdateGroupReqVO {

    @Schema(description = "设备 ID 列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "设备 ID 列表不能为空")
    private List<Long> ids;

    @Schema(description = "目标分组 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "分组 ID 不能为空")
    private Long groupId;

}
