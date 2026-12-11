package cn.iocoder.dfy.module.iot.controller.admin.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Max;

/**
 * TCP扫描扫描请求DTO
 * 包含TCP设备扫描的参数，用于接收前端传递的IP范围、端口范围等扫描配置信息
 *
 * @author lwc
 * @date 2025-07-30
 */
@Data
@Schema(description = "管理后台 - TCP设备协议扫描请求参数")
public class IotScanBkRequest {

    /**
     * 设备地址（可选）
     */
    @Schema(description = "设备地址（可选）",
            example = "127.0.0.1",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String address;

    /**
     * IP范围，CIDR表示法（例如"192.168.1.0/24"）或单个IP
     */
    @Schema(description = "IP范围，支持CIDR格式（如192.168.1.0/24）或单个IP（如192.168.1.100）",
            example = "192.168.1.0/24",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "IP范围不能为空")
    private String ipRange;

    /**
     * 端口范围（例如"8080-8090"）或单个端口
     */
    @Schema(description = "端口范围，支持连续范围（如8080-8090）或单个端口（如502）",
            example = "502-505",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "端口范围不能为空")
    private String portRange;

    /**
     * 连接超时（毫秒）
     */
    @Schema(description = "连接超时时间（毫秒），默认3000毫秒，范围1000-10000",
            example = "3000",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Positive(message = "超时时间必须为正整数")
    @Max(value = 10000, message = "超时时间不能超过10000毫秒")
    private Integer timeout = 3000;



}
