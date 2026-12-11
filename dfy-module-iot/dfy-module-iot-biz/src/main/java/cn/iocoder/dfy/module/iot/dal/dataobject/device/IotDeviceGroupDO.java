package cn.iocoder.dfy.module.iot.dal.dataobject.device;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO;

/**
 * 设备分组 DO
 *
 * @author dfy
 */
@TableName("iot_device_group")
@KeySequence("iot_device_group_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IotDeviceGroupDO extends BaseDO {

    /**
     * 分组 ID
     */
    @TableId
    private Long id;
    /**
     * 分组名字
     */
    private String name;
    /**
     * 分组状态
     */
    private Integer status;
    /**
     * 分组描述
     */
    private String description;
    /**
     * 设备数量
     */
    private Long deviceCount;

}