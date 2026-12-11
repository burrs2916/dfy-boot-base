package cn.iocoder.dfy.module.iot.controller.admin.device.vo.device;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - IoT设备 Response VO")
@Data
@ExcelIgnoreUnannotated
public class IotDeviceRespVO {

    @Schema(description = "设备ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4257")
    @ExcelProperty("设备ID")
    private Long id;

    @Schema(description = "设备唯一标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("设备唯一标识")
    private String deviceKey;

    @Schema(description = "设备ID（边缘网关生成的唯一标识）")
    @ExcelProperty("设备ID")
    private String deviceId;

    @Schema(description = "原始设备ID（分控器的原始编号）")
    @ExcelProperty("原始设备ID")
    private String originalDeviceId;

    @Schema(description = "父设备ID（用于设备层级关系）")
    @ExcelProperty("父设备ID")
    private String parentDeviceId;

    @Schema(description = "设备序列号")
    @ExcelProperty("设备序列号")
    private String serialNumber;

    @Schema(description = "设备备注名称")
    @ExcelProperty("设备备注名称")
    private String nickname;

    @Schema(description = "设备分组ID", example = "1")
    @ExcelProperty("设备分组ID")
    private Long deviceGroupId;

    @Schema(description = "产品编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "18")
    @ExcelProperty("产品编码")
    private Long productCode;

    @Schema(description = "父产品编码")
    @ExcelProperty("父产品编码")
    private Long parentProductCode;

    @Schema(description = "边缘节点ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("边缘节点ID")
    private String nodeId;

    @Schema(description = "协议实例编码")
    @ExcelProperty("协议实例编码")
    private String protocolInstanceCode;

    @Schema(description = "连接ID")
    @ExcelProperty("连接ID")
    private String connectionId;

    @Schema(description = "设备状态(0-离线 1-在线)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("设备状态")
    private Integer state;

    @Schema(description = "最后上线时间")
    @ExcelProperty("最后上线时间")
    private LocalDateTime onlineTime;

    @Schema(description = "最后离线时间")
    @ExcelProperty("最后离线时间")
    private LocalDateTime offlineTime;

    @Schema(description = "最后心跳时间")
    @ExcelProperty("最后心跳时间")
    private LocalDateTime lastHeartbeat;

    @Schema(description = "设备IP")
    @ExcelProperty("设备IP")
    private String ip;

    @Schema(description = "设备MAC地址")
    @ExcelProperty("设备MAC地址")
    private String macAddress;

    @Schema(description = "纬度")
    @ExcelProperty("纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    @ExcelProperty("经度")
    private BigDecimal longitude;

    @Schema(description = "高度")
    @ExcelProperty("高度")
    private BigDecimal altitude;

    @Schema(description = "地区编码")
    @ExcelProperty("地区编码")
    private Integer areaId;

    @Schema(description = "详细地址")
    @ExcelProperty("详细地址")
    private String address;

    @Schema(description = "设备标签（逗号分隔）")
    @ExcelProperty("设备标签")
    private String deviceTags;

    @Schema(description = "设备配置(JSON格式)")
    @ExcelProperty("设备配置")
    private String config;

    @Schema(description = "扩展数据(JSON格式)")
    @ExcelProperty("扩展数据")
    private String extraData;

    @Schema(description = "设备类型显示名", example = "红外传感器")
    @ExcelProperty("设备类型")
    private String deviceType;

    @Schema(description = "设备分类", example = "sensor")
    @ExcelProperty("设备分类")
    private String deviceCategory;

    @Schema(description = "设备类型原始位")
    @ExcelProperty("设备类型原始位")
    private Integer deviceTypeRaw;

    @Schema(description = "设备状态字符串", example = "online")
    @ExcelProperty("设备状态字符串")
    private String status;

    @Schema(description = "故障原因描述", example = "分控器通讯故障")
    @ExcelProperty("故障原因")
    private String faultReason;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

}
