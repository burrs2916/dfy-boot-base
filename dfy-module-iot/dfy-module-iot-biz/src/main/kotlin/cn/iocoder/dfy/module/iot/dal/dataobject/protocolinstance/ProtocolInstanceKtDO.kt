package cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance

import com.baomidou.mybatisplus.annotation.KeySequence
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableName
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO
import java.time.LocalDateTime

/**
 * 协议运行实例表 - Kotlin 专用 DO
 *
 * @author dfy
 */
@TableName("iot_protocol_instance", autoResultMap = true)
@KeySequence("iot_protocol_instance_seq")
data class ProtocolInstanceKtDO(
    /**
     * 协议实例ID
     */
    @TableId
    var id: Long? = null,

    /**
     * 协议定义CODE
     */
    var protocolCode: String? = null,

    /**
     * 协议解析器编码
     */
    var parserCode: String? = null,

    /**
     * 实例编码，建议格式: {protocol_code}-{transport}-{port}
     */
    var instanceCode: String? = null,

    /**
     * 实例名称
     */
    var instanceName: String? = null,

    /**
     * 期望状态：STOPPED/RUNNING
     */
    var desiredState: String? = null,

    /**
     * 运行状态：STOPPED/STARTING/RUNNING/STOPPING/ERROR
     */
    var runtimeState: String? = null,

    /**
     * 控制指令版本号，用于并发控制
     */
    var controlVersion: Long? = null,

    /**
     * 绑定地址
     */
    var host: String? = null,

    /**
     * 监听端口（匹配 Java Integer）
     */
    var port: Int? = null,

    /**
     * 实例级配置（覆盖协议定义的default_config）
     */
    @TableField(typeHandler = JacksonTypeHandler::class)
    var config: Map<String, Any>? = null,

    /**
     * Rust运行实例ID（如task_id/uuid）
     */
    var runtimeId: String? = null,

    /**
     * 最后心跳时间
     */
    var lastHeartbeat: LocalDateTime? = null,

    /**
     * 最近一次错误信息
     */
    var lastError: String? = null,

    /**
     * 错误次数累计（匹配 Java Integer）
     */
    var errorCount: Int? = null,

    /**
     * 节点ID
     */
    var nodeId: String? = null,

    /**
     * 是否允许该实例运行（匹配 Java Boolean）
     */
    var enabled: Boolean? = null,

    /**
     * 是否对前端展示（匹配 Java Boolean）
     */
    var visible: Boolean? = null,

    /**
     * 通信角色：SERVER / CLIENT / INTERNAL
     */
    var role: String? = null
) : BaseDO() {
    // 空构造函数：兼容 MyBatis 反射实例化（必须保留）
    constructor() : this( null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null)
}