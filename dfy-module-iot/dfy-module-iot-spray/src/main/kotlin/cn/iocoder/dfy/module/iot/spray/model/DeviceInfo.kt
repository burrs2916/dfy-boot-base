package cn.iocoder.dfy.module.iot.spray.model

import java.time.LocalDateTime
import javax.persistence.*

/**
 * 设备信息实体类
 * 
 * 存储喷雾设备的基本信息和状态
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Entity
@Table(name = "iot_spray_device")
class DeviceInfo {
    
    /**
     * 设备ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
    
    /**
     * 设备IP地址
     */
    @Column(nullable = false, length = 50)
    var ip: String? = null
    
    /**
     * 设备MAC地址
     */
    @Column(length = 50)
    var mac: String? = null
    
    /**
     * 设备编码
     */
    @Column(length = 50)
    var deviceCode: String? = null
    
    /**
     * 设备名称
     */
    @Column(length = 100)
    var name: String? = null
    
    /**
     * 设备型号
     */
    @Column(length = 50)
    var model: String? = null
    
    /**
     * 设备状态
     * 0: 离线
     * 1: 在线
     * 2: 喷雾中
     * 3: 故障
     * 4: 维护中
     */
    @Column(nullable = false)
    var status: Int = 0
    
    /**
     * 错误码
     */
    @Column
    var errorCode: Int = 0
    
    /**
     * 固件版本
     */
    @Column(length = 50)
    var firmwareVersion: String? = null
    
    /**
     * 水箱容量百分比
     */
    @Column
    var waterLevel: Int = 0
    
    /**
     * 喷雾强度
     */
    @Column
    var sprayIntensity: Int = 0
    
    /**
     * 喷雾间隔（秒）
     */
    @Column
    var sprayInterval: Int = 0
    
    /**
     * 喷雾持续时间（秒）
     */
    @Column
    var sprayDuration: Int = 0
    
    /**
     * 温度阈值
     */
    @Column
    var temperatureThreshold: Float = 0.0f
    
    /**
     * 湿度阈值
     */
    @Column
    var humidityThreshold: Int = 0
    
    /**
     * 自动模式
     */
    @Column
    var autoMode: Boolean = false
    
    /**
     * 最后通信时间
     */
    @Column
    var lastCommunicationTime: LocalDateTime? = null
    
    /**
     * 创建时间
     */
    @Column(nullable = false)
    var createTime: LocalDateTime = LocalDateTime.now()
    
    /**
     * 更新时间
     */
    @Column(nullable = false)
    var updateTime: LocalDateTime = LocalDateTime.now()
    
    /**
     * 备注
     */
    @Column(length = 500)
    var remark: String? = null
}