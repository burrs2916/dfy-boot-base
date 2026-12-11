package cn.iocoder.dfy.module.iot.test.model

import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import javax.persistence.*

/**
 * 设备信息实体类
 * 
 * 用于存储发现的设备信息
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Entity
@Table(name = "iot_test_device")
data class DeviceEntity(
    /**
     * 设备ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    /**
     * 设备IP地址
     */
    @Column(nullable = false)
    val ip: String,
    
    /**
     * 设备MAC地址
     */
    @Column
    var mac: String? = null,
    
    /**
     * 设备名称
     */
    @Column
    var name: String? = null,
    
    /**
     * 设备类型
     */
    @Column
    var type: String? = null,
    
    /**
     * 设备状态
     */
    @Column(nullable = false)
    var status: String,
    
    /**
     * 开放端口列表，以逗号分隔
     */
    @Column
    var openPorts: String? = null,
    
    /**
     * 连接类型
     */
    @Column(nullable = false)
    val connectionType: String,
    
    /**
     * 最后通信时间
     */
    @Column
    var lastCommunicationTime: LocalDateTime? = null,
    
    /**
     * 设备元数据，JSON格式
     */
    @Column(columnDefinition = "TEXT")
    var metadata: String? = null,
    
    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createTime: LocalDateTime? = null,
    
    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(nullable = false)
    var updateTime: LocalDateTime? = null
)

/**
 * 设备通信记录实体类
 * 
 * 用于记录设备通信历史
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Entity
@Table(name = "iot_test_communication_log")
data class CommunicationLogEntity(
    /**
     * 日志ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    /**
     * 设备ID
     */
    @Column(nullable = false)
    val deviceId: Long,
    
    /**
     * 设备IP地址
     */
    @Column(nullable = false)
    val deviceIp: String,
    
    /**
     * 通信方向
     */
    @Column(nullable = false)
    val direction: String,
    
    /**
     * 消息内容
     */
    @Column(columnDefinition = "TEXT")
    val message: String,
    
    /**
     * 原始消息内容（二进制表示）
     */
    @Column(columnDefinition = "TEXT")
    val rawMessage: String? = null,
    
    /**
     * 消息格式
     */
    @Column
    val format: String? = null,
    
    /**
     * 通信时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val communicationTime: LocalDateTime? = null
)

/**
 * 通信方向枚举
 */
enum class CommunicationDirection {
    INBOUND,   // 入站消息（设备发送到服务器）
    OUTBOUND   // 出站消息（服务器发送到设备）
}