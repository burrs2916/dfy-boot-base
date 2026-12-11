package cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO;

/**
 * 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护 DO
 *
 * @author dfy
 */
@TableName("iot_protocol_instance")
@KeySequence("iot_protocol_instance_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProtocolInstanceDO extends BaseDO {

    /**
     * 协议实例ID
     */
    @TableId
    private Long id;
    /**
     * 协议定义CODE
     */
    private String protocolCode;
    /**
     * 协议解析器编码
     */
    private String parserCode;
    /**
     * 实例编码，建议格式: {protocol_code}-{transport}-{port}
     */
    private String instanceCode;
    /**
     * 实例名称
     */
    private String instanceName;
    /**
     * 期望状态：STOPPED/RUNNING
     */
    private String desiredState;
    /**
     * 运行状态：STOPPED/STARTING/RUNNING/STOPPING/ERROR
     */
    private String runtimeState;
    /**
     * 控制指令版本号，用于并发控制
     */
    private Long controlVersion;
    /**
     * 绑定地址
     */
    private String host;
    /**
     * 监听端口
     */
    private Integer port;
    /**
     * 实例级配置（覆盖协议定义的default_config）
     */
    private String config;
    /**
     * Rust运行实例ID（如task_id/uuid）
     */
    private String runtimeId;
    /**
     * 最后心跳时间
     */
    private LocalDateTime lastHeartbeat;
    /**
     * 最近一次错误信息
     */
    private String lastError;
    /**
     * 错误次数累计
     */
    private Integer errorCount;
    /**
     * 节点ID
     */
    private String nodeId;
    /**
     * 是否允许该实例运行
     */
    private Boolean enabled;
    /**
     * 是否对前端展示
     */
    private Boolean visible;
    /**
     * 通信角色：SERVER / CLIENT / INTERNAL
     */
    private String role;
}