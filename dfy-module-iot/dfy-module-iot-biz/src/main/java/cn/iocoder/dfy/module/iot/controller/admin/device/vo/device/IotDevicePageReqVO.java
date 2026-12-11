package cn.iocoder.dfy.module.iot.controller.admin.device.vo.device;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.dfy.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - IoT设备分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class IotDevicePageReqVO extends PageParam {

    @Schema(description = "设备唯一标识")
    private String deviceKey;

    @Schema(description = "设备ID（边缘网关生成的唯一标识）")
    private String deviceId;

    @Schema(description = "父设备ID")
    private String parentDeviceId;

    @Schema(description = "设备序列号")
    private String serialNumber;

    @Schema(description = "设备备注名称")
    private String nickname;

    @Schema(description = "设备分组ID")
    private Long deviceGroupId;

    @Schema(description = "产品编码")
    private Long productCode;

    @Schema(description = "产品编码列表（多个产品）")
    private java.util.List<Long> productCodes;

    @Schema(description = "父产品编码")
    private Long parentProductCode;

    @Schema(description = "边缘节点ID")
    private String nodeId;

    @Schema(description = "协议实例编码")
    private String protocolInstanceCode;

    @Schema(description = "设备状态(0-离线 1-在线)")
    private Integer state;

    @Schema(description = "最后上线时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] onlineTime;

    @Schema(description = "最后离线时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] offlineTime;

    @Schema(description = "设备IP")
    private String ip;

    @Schema(description = "设备MAC地址")
    private String macAddress;

    @Schema(description = "设备标签")
    private String deviceTags;

    @Schema(description = "设备分类（main_controller / sub_controller / sensor）")
    private String deviceCategory;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
