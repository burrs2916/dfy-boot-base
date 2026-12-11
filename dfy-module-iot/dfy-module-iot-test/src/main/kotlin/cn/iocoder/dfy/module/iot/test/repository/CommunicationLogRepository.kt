package cn.iocoder.dfy.module.iot.test.repository

import cn.iocoder.dfy.module.iot.test.model.CommunicationLogEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

/**
 * 通信日志数据访问接口
 * 
 * 提供通信日志的CRUD操作
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Repository
interface CommunicationLogRepository : JpaRepository<CommunicationLogEntity, Long> {
    
    /**
     * 根据设备ID查找通信日志
     * 
     * @param deviceId 设备ID
     * @return 通信日志实体列表
     */
    fun findByDeviceId(deviceId: Long): List<CommunicationLogEntity>
    
    /**
     * 根据设备IP地址查找通信日志
     * 
     * @param deviceIp 设备IP地址
     * @return 通信日志实体列表
     */
    fun findByDeviceIp(deviceIp: String): List<CommunicationLogEntity>
    
    /**
     * 根据通信方向查找通信日志
     * 
     * @param direction 通信方向
     * @return 通信日志实体列表
     */
    fun findByDirection(direction: String): List<CommunicationLogEntity>
    
    /**
     * 查找指定时间段内的通信日志
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 通信日志实体列表
     */
    fun findByCommunicationTimeBetween(startTime: LocalDateTime, endTime: LocalDateTime): List<CommunicationLogEntity>
    
    /**
     * 根据设备ID和通信方向查找通信日志
     * 
     * @param deviceId 设备ID
     * @param direction 通信方向
     * @return 通信日志实体列表
     */
    fun findByDeviceIdAndDirection(deviceId: Long, direction: String): List<CommunicationLogEntity>
    
    /**
     * 根据设备IP地址和通信方向查找通信日志
     * 
     * @param deviceIp 设备IP地址
     * @param direction 通信方向
     * @return 通信日志实体列表
     */
    fun findByDeviceIpAndDirection(deviceIp: String, direction: String): List<CommunicationLogEntity>
}