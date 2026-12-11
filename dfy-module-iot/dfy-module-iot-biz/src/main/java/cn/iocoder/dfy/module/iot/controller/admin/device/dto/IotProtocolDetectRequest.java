package cn.iocoder.dfy.module.iot.controller.admin.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Max;

/**
 * 协议检测请求DTO
 * 包含设备协议检测的参数，用于接收前端传递的设备地址、端口等检测所需信息
 *
 * @author lwc
 * @date 2025-07-30
 */
@Data
@Schema(description = "管理后台 - 设备协议检测请求参数")
public class IotProtocolDetectRequest {

    /**
     * 设备地址（IP或主机名）
     */
    @Schema(description = "设备地址（支持IP或主机名）", example = "192.168.1.100", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备地址不能为空")
    private String address;

    /**
     * 设备端口
     */
    @Schema(description = "设备端口号", example = "502", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "设备端口不能为空")
    @Positive(message = "设备端口必须为正整数")
    @Max(value = 65535, message = "设备端口不能超过65535")
    private Integer port;

    /**
     * 检测超时（毫秒）
     */
    @Schema(description = "检测超时时间（毫秒），默认5000毫秒", example = "5000", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Positive(message = "超时时间必须为正整数")
    @Max(value = 30000, message = "超时时间不能超过30000毫秒")
    private Integer timeout = 5000;

    // 因使用@Data注解，Lombok会自动生成getter、setter等方法，故无需手动编写
}
