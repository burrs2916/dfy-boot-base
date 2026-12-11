package cn.iocoder.dfy.module.iot.controller.admin.device.vo.device;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 已发现设备值对象
 * 包含已发现设备的信息
 */
@Schema(description = "管理后台 - IoT设备，已发现设备信息")
@Data
public class IotDiscoveredBkDeviceVO {

    @Schema(description = "设备IP")
    private String ip;

    @Schema(description = "设备端口")
    private Integer port;

    @Schema(description = "设备协议")
    private String protocol;

    @Schema(description = "设备类型")
    private String deviceType;

    @Schema(description = "设备状态(0-未激活 1-离线 2-在线 3-禁用)", requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;

    @Schema(description = "设备MAC地址")
    private String macAddress;

    @Schema(description = "设备序列号码")
    private String serialNumber;

}