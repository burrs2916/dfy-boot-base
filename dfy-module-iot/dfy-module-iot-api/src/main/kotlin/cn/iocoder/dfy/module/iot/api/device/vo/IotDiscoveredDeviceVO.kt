package cn.iocoder.dfy.module.iot.api.device.vo

import io.swagger.v3.oas.annotations.media.Schema

/**
 * 已发现设备值对象
 * 包含已发现设备的信息
 */
@Schema(description = "管理后台 - IoT设备，已发现设备信息")
class IotDiscoveredDeviceVO {

    @Schema(description = "设备IP")
    var ip: String? = null

    @Schema(description = "设备端口")
    var port: Int? = null

    @Schema(description = "设备协议")
    var protocol: String? = null

    @Schema(description = "设备类型")
    var deviceType: String? = null

    @Schema(description = "设备状态(0-未激活 1-离线 2-在线 3-禁用)", requiredMode = Schema.RequiredMode.REQUIRED)
    var status: String? = null

    @Schema(description = "设备MAC地址")
    var macAddress: String? = null

    @Schema(description = "设备序列号码")
    var serialNumber: String? = null

    @Schema(description = "错误信息")
    var message: String? = null

    @Schema(description = "固件版本")
    var firmwareVersion: String? = null

    @Schema(description = "元数据信息")
    var metadata: Map<String, Any>? = null

    @Schema(description = "设备ID")
    var deviceId: String? = null

    @Schema(description = "发现时间")
    var discoveryTime: Long? = null

    @Schema(description = "最后通信时间")
    var lastMessageTime: Long? = null

    @Schema(description = "连接类型(active-主动扫描, passive-被动连接)")
    var connectionType: String? = null

    @Schema(description = "产品标识")
    var productKey: String? = null

    @Schema(description = "设备标签")
    var tags: List<String>? = null

    @Schema(description = "开放端口列表")
    var openPorts: List<Int>? = null
}