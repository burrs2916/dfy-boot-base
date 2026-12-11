package cn.iocoder.dfy.module.iot.dal.dataobject.device;

import lombok.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO;

/**
 * IoT设备 DO
 *
 * @author dfy
 */
@TableName("iot_device")
@KeySequence("iot_device_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IotDeviceDO extends BaseDO {

    @TableId
    private Long id;

    private String deviceKey;

    private String deviceId;

    private String originalDeviceId;

    private String parentDeviceId;

    private String serialNumber;

    private String nickname;

    private Long deviceGroupId;

    private Long productCode;

    private Long parentProductCode;

    /**
     * 设备类型显示名（例："红外传感器"、"喷雾分控器"）
     */
    private String deviceType;

    /**
     * 设备分类（main_controller / sub_controller / sensor）
     */
    private String deviceCategory;

    /**
     * 设备类型原始位（报警传感器对应协议位编号，可空）
     */
    private Integer deviceTypeRaw;

    /**
     * 设备状态字符串（"online" / "offline" / "fault"），冗余表达 iot_device.state，
     * 便于前端 / SQL 直接按字符串过滤。"fault" 表示在线但有故障。
     */
    private String status;

    /**
     * 故障原因描述（status="fault" 时有值）
     */
    private String faultReason;

    private String nodeId;

    private String protocolInstanceCode;

    private String connectionId;

    private Integer state;

    private LocalDateTime onlineTime;

    private LocalDateTime offlineTime;

    private LocalDateTime lastHeartbeat;

    private String ip;

    private String macAddress;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private BigDecimal altitude;

    private Integer areaId;

    private String address;

    private String deviceTags;

    private String config;

    private String extraData;

}
