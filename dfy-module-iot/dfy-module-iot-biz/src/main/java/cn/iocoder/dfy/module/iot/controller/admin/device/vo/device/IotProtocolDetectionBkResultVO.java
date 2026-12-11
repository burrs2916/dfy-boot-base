package cn.iocoder.dfy.module.iot.controller.admin.device.vo.device;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 协议检测结果值对象
 * 包含协议检测操作返回的设备详细信息，用于管理后台展示检测结果
 *
 * @author lwc
 * @date 2025-07-30
 */
@Schema(description = "管理后台 - IoT设备协议检测结果")
@Data
public class IotProtocolDetectionBkResultVO {


    @Schema(description = "设备IP")
    private String ip;

    @Schema(description = "设备端口")
    private Integer port;


    @Schema(description = "设备状态(0-未激活 1-离线 2-在线 3-禁用)", requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;


    @Schema(description = "检测到的协议类型", example = "Modbus-TCP", requiredMode = Schema.RequiredMode.REQUIRED)
    private String protocol;

    @Schema(description = "设备类型", example = "矿用隔爆兼本安型分站", requiredMode = Schema.RequiredMode.REQUIRED)
    private String deviceType;

    @Schema(description = "设备MAC地址", example = "00:1A:2B:3C:4D:5E", requiredMode = Schema.RequiredMode.REQUIRED)
    private String macAddress;

    @Schema(description = "设备唯一序列号", example = "SN20250730001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String serialNumber;

    @Schema(description = "设备固件版本", example = "V2.3.5", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String firmwareVersion;

    @Schema(description = "设备制造商", example = "某矿山设备有限公司", requiredMode = Schema.RequiredMode.REQUIRED)
    private String manufacturer;

}
