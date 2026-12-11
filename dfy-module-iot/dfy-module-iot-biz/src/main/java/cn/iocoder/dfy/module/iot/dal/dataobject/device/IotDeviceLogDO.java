package cn.iocoder.dfy.module.iot.dal.dataobject.device;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO;

/**
 * 设备日志 DO
 *
 * @author dfy
 */
@TableName("iot_device_log")
@KeySequence("iot_device_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IotDeviceLogDO extends BaseDO {

    /**
     * 日志编号
     */
    @TableId(type = IdType.INPUT)
    private String id;
    /**
     * 产品标识
     */
    private String productKey;
    /**
     * 设备标识
     */
    private String deviceKey;
    /**
     * 消息类型
     */
    private String type;
    /**
     * 标识符
     */
    private String identifier;
    /**
     * 日志内容
     */
    private String content;
    /**
     * 上报时间
     */
    private LocalDateTime reportTime;
    /**
     * 记录时间戳
     */
    private LocalDateTime ts;

}