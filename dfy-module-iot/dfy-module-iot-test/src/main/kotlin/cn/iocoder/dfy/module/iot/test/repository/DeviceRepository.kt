package cn.iocoder.dfy.module.iot.test.repository

import cn.iocoder.dfy.module.iot.test.model.DeviceEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

/**
 * 设备信息数据访问接口
 * 
 * 提供设备信息的CRUD操作
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Repository
interface DeviceRepository : JpaRepository<DeviceEntity, Long> {
    
    /**
     * 根据IP地址查找设备
     * 
     * @param ip 设备IP地址
     * @return 设备实体，如果不存在则返回null
     */
    fun findByIp(ip: String): DeviceEntity?
    
    /**
     * 根据状态查找设备列表
     * 
     * @param status 设备状态
     * @return 设备实体列表
     */
    fun findByStatus(status: String): List<DeviceEntity>
    
    /**
     * 查找指定时间段内更新过的设备
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 设备实体列表
     */
    fun findByUpdateTimeBetween(startTime: LocalDateTime, endTime: LocalDateTime): List<DeviceEntity>
    
    /**
     * 查找包含指定端口的设备
     * 
     * @param port 端口号
     * @return 设备实体列表
     */
    @Query("SELECT d FROM DeviceEntity d WHERE d.openPorts LIKE %:port% OR d.openPorts LIKE %:port%")
    fun findByPortContaining(port: String): List<DeviceEntity>
    
    /**
     * 根据连接类型查找设备
     * 
     * @param connectionType 连接类型
     * @return 设备实体列表
     */
    fun findByConnectionType(connectionType: String): List<DeviceEntity>
}