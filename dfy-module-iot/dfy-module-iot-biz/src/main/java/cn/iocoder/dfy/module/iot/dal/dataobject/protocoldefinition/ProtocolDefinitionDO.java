package cn.iocoder.dfy.module.iot.dal.dataobject.protocoldefinition;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO;

/**
 * 协议定义 DO
 *
 * @author dfy
 */
@TableName("iot_protocol_definition")
@KeySequence("iot_protocol_definition_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProtocolDefinitionDO extends BaseDO {

    /**
     * 协议定义ID
     */
    @TableId
    private Long id;
    /**
     * 协议唯一标识，如 tcp/mqtt/http
     */
    private String code;
    /**
     * 协议名称
     */
    private String name;
    /**
     * 所属协议分类CODE
     */
    private String categoryCode;
    /**
     * 是否在系统中启用（系统级）
     */
    private Boolean enabled;
    /**
     * 是否对前端可见
     */
    private Boolean visible;
    /**
     * 是否允许配置参数
     */
    private Boolean configurable;
    /**
     * 默认监听端口（可为空）
     */
    private Integer defaultPort;
    /**
     * 默认协议配置模板（JSON）
     */
    private String defaultConfig;
    /**
     * 传输类型：tcp/udp/http/ws
     */
    private String transportType;
    /**
     * 协议描述
     */
    private String description;

}