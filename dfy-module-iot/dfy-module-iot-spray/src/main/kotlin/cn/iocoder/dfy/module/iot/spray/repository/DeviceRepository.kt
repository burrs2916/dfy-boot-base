package cn.iocoder.dfy.module.iot.spray.repository

import cn.iocoder.dfy.module.iot.spray.model.DeviceInfo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

/**
 * 设备信息仓库
 * 
 * 提供设备信息的存储和查询功能
 * 
 * @author lwc
 * @date 2023-07-05
 */
@Repository
interface DeviceRepository : JpaRepository<DeviceInfo, Long> {
    
    /**
     * 根据IP地址查找设备
     * 
     * @param ip IP地址
     * @return 设备信息，如果未找到则返回null
     */
    fun findByIp(ip: String): Optional<DeviceInfo>
    
    /**
     * 根据MAC地址查找设备
     * 
     * @param mac MAC地址
     * @return 设备信息，如果未找到则返回null
     */
    fun findByMac(mac: String): Optional<DeviceInfo>
    
    /**
     * 根据设备编码查找设备
     * 
     * @param deviceCode 设备编码
     * @return 设备信息，如果未找到则返回null
     */
    fun findByDeviceCode(deviceCode: String): Optional<DeviceInfo>
    
    /**
     * 根据状态查找设备列表
     * 
     * @param status 设备状态
     * @return 设备信息列表
     */
    fun findByStatus(status: Int): List<DeviceInfo>
    
    /**
     * 根据IP地址和状态查找设备
     * 
     * @param ip IP地址
     * @param status 设备状态
     * @return 设备信息，如果未找到则返回null
     */
    fun findByIpAndStatus(ip: String, status: Int): Optional<DeviceInfo>
}