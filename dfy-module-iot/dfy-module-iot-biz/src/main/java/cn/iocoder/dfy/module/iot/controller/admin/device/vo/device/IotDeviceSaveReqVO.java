package cn.iocoder.dfy.module.iot.controller.admin.device.vo.device;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.math.BigDecimal;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - IoT设备新增/修改 Request VO")
@Data
public class IotDeviceSaveReqVO {

    @Schema(description = "设备ID", example = "4257")
    private Long id;

    @Schema(description = "设备唯一标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "设备唯一标识不能为空")
    private String deviceKey;

    @Schema(description = "设备ID（边缘网关生成的唯一标识）")
    private String deviceId;

    @Schema(description = "原始设备ID（分控器的原始编号）")
    private String originalDeviceId;

    @Schema(description = "父设备ID（用于设备层级关系）")
    private String parentDeviceId;

    @Schema(description = "设备序列号")
    private String serialNumber;

    @Schema(description = "设备备注名称")
    private String nickname;

    @Schema(description = "设备分组ID", example = "1")
    private Long deviceGroupId;

    @Schema(description = "产品编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "18")
    @NotNull(message = "产品编码不能为空")
    private Long productCode;

    @Schema(description = "父产品编码")
    private Long parentProductCode;

    @Schema(description = "边缘节点ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "边缘节点ID不能为空")
    private String nodeId;

    @Schema(description = "协议实例编码")
    private String protocolInstanceCode;

    @Schema(description = "连接ID")
    private String connectionId;

    @Schema(description = "设备状态(0-离线 1-在线)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "设备状态不能为空")
    private Integer state;

    @Schema(description = "最后上线时间")
    private LocalDateTime onlineTime;

    @Schema(description = "最后离线时间")
    private LocalDateTime offlineTime;

    @Schema(description = "最后心跳时间")
    private LocalDateTime lastHeartbeat;

    @Schema(description = "设备IP")
    private String ip;

    @Schema(description = "设备MAC地址")
    private String macAddress;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "高度")
    private BigDecimal altitude;

    @Schema(description = "地区编码")
    private Integer areaId;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "设备标签（逗号分隔）")
    private String deviceTags;

    @Schema(description = "设备配置(JSON格式)")
    private String config;

    @Schema(description = "扩展数据(JSON格式)")
    private String extraData;

}
