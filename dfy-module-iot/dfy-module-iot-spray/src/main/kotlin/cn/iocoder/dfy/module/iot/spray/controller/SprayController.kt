package cn.iocoder.dfy.module.iot.spray.controller

import cn.iocoder.dfy.module.iot.spray.model.DeviceInfo
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayConstants
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayProtocolHandler
import cn.iocoder.dfy.module.iot.spray.service.SprayService
import cn.iocoder.dfy.module.iot.spray.utils.HexUtils
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * 喷雾控制器
 * 
 * 提供喷雾设备管理和控制的REST API
 * 
 * @author lwc
 * @date 2023-07-05
 */
@RestController
@RequestMapping("/spray")
class SprayController(
    private val sprayService: SprayService,
    private val sprayProtocolHandler: SprayProtocolHandler,
    private val hexUtils: HexUtils
) {
    private val logger = LoggerFactory.getLogger(SprayController::class.java)
    
    /**
     * 获取所有设备
     * 
     * @return 设备列表
     */
    @GetMapping("/devices")
    fun getAllDevices(): ResponseEntity<List<DeviceInfo>> {
        return ResponseEntity.ok(sprayService.getAllDevices())
    }
    
    /**
     * 获取在线设备
     * 
     * @return 在线设备列表
     */
    @GetMapping("/devices/online")
    fun getOnlineDevices(): ResponseEntity<List<DeviceInfo>> {
        return ResponseEntity.ok(sprayService.getOnlineDevices())
    }
    
    /**
     * 获取喷雾中的设备
     * 
     * @return 喷雾中的设备列表
     */
    @GetMapping("/devices/spraying")
    fun getSprayingDevices(): ResponseEntity<List<DeviceInfo>> {
        return ResponseEntity.ok(sprayService.getSprayingDevices())
    }
    
    /**
     * 获取设备详情
     * 
     * @param id 设备ID
     * @return 设备信息
     */
    @GetMapping("/devices/{id}")
    fun getDeviceById(@PathVariable id: Long): ResponseEntity<DeviceInfo> {
        val device = sprayService.getDeviceById(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(device)
    }
    
    /**
     * 扫描网络设备
     * 
     * @param cidr CIDR格式的网段表示，如"192.168.1.0/24"
     * @param ports 要扫描的端口列表，逗号分隔
     * @param timeout 连接超时时间(毫秒)
     * @param threads 扫描线程数
     * @return 发现的设备数量
     */
    @PostMapping("/scan")
    fun scanDevices(
        @RequestParam cidr: String,
        @RequestParam ports: String,
        @RequestParam(defaultValue = "5000") timeout: Int,
        @RequestParam(defaultValue = "10") threads: Int
    ): ResponseEntity<Map<String, Any>> {
        val portList = ports.split(",").map { it.trim().toInt() }
        
        val count = runBlocking {
            sprayService.scanDevices(cidr, portList, timeout, threads)
        }
        
        return ResponseEntity.ok(mapOf(
            "success" to true,
            "message" to "扫描完成",
            "discoveredCount" to count
        ))
    }
    
    /**
     * 启动设备喷雾
     * 
     * @param id 设备ID
     * @return 操作结果
     */
    @PostMapping("/devices/{id}/start")
    fun startSpray(@PathVariable id: Long): ResponseEntity<Map<String, Any>> {
        val success = runBlocking {
            sprayService.startSpray(id)
        }
        
        return if (success) {
            ResponseEntity.ok(mapOf(
                "success" to true,
                "message" to "启动喷雾成功"
            ))
        } else {
            ResponseEntity.ok(mapOf(
                "success" to false,
                "message" to "启动喷雾失败"
            ))
        }
    }
    
    /**
     * 停止设备喷雾
     * 
     * @param id 设备ID
     * @return 操作结果
     */
    @PostMapping("/devices/{id}/stop")
    fun stopSpray(@PathVariable id: Long): ResponseEntity<Map<String, Any>> {
        val success = runBlocking {
            sprayService.stopSpray(id)
        }
        
        return if (success) {
            ResponseEntity.ok(mapOf(
                "success" to true,
                "message" to "停止喷雾成功"
            ))
        } else {
            ResponseEntity.ok(mapOf(
                "success" to false,
                "message" to "停止喷雾失败"
            ))
        }
    }
    
    /**
     * 设置喷雾参数
     * 
     * @param id 设备ID
     * @param intensity 喷雾强度(0-100)
     * @param interval 喷雾间隔(秒)
     * @param duration 喷雾持续时间(秒)
     * @param temperatureThreshold 温度阈值(摄氏度)
     * @param humidityThreshold 湿度阈值(%)
     * @param autoMode 是否自动模式
     * @return 操作结果
     */
    @PostMapping("/devices/{id}/params")
    fun setSprayParams(
        @PathVariable id: Long,
        @RequestParam intensity: Int,
        @RequestParam interval: Int,
        @RequestParam duration: Int,
        @RequestParam temperatureThreshold: Float,
        @RequestParam humidityThreshold: Int,
        @RequestParam autoMode: Boolean
    ): ResponseEntity<Map<String, Any>> {
        val success = runBlocking {
            sprayService.setSprayParams(
                id = id,
                intensity = intensity,
                interval = interval,
                duration = duration,
                temperatureThreshold = temperatureThreshold,
                humidityThreshold = humidityThreshold,
                autoMode = autoMode
            )
        }
        
        return if (success) {
            ResponseEntity.ok(mapOf(
                "success" to true,
                "message" to "设置参数成功"
            ))
        } else {
            ResponseEntity.ok(mapOf(
                "success" to false,
                "message" to "设置参数失败"
            ))
        }
    }
    
    /**
     * 获取设备状态
     * 
     * @param id 设备ID
     * @return 操作结果
     */
    @GetMapping("/devices/{id}/status")
    fun getDeviceStatus(@PathVariable id: Long): ResponseEntity<Map<String, Any>> {
        val success = runBlocking {
            sprayService.getDeviceStatus(id)
        }
        
        val device = sprayService.getDeviceById(id)
        
        return if (success && device != null) {
            ResponseEntity.ok(mapOf(
                "success" to true,
                "message" to "获取状态成功",
                "status" to device.status,
                "statusText" to getStatusText(device.status),
                "errorCode" to device.errorCode,
                "errorText" to getErrorText(device.errorCode),
                "waterLevel" to device.waterLevel
            ))
        } else {
            ResponseEntity.ok(mapOf(
                "success" to false,
                "message" to "获取状态失败"
            ))
        }
    }
    
    /**
     * 删除设备
     * 
     * @param id 设备ID
     * @return 操作结果
     */
    @DeleteMapping("/devices/{id}")
    fun deleteDevice(@PathVariable id: Long): ResponseEntity<Map<String, Any>> {
        val success = sprayService.deleteDevice(id)
        
        return if (success) {
            ResponseEntity.ok(mapOf(
                "success" to true,
                "message" to "删除设备成功"
            ))
        } else {
            ResponseEntity.ok(mapOf(
                "success" to false,
                "message" to "删除设备失败"
            ))
        }
    }
    
    /**
     * 清空所有设备
     * 
     * @return 操作结果
     */
    @DeleteMapping("/devices")
    fun clearAllDevices(): ResponseEntity<Map<String, Any>> {
        val success = sprayService.clearAllDevices()
        
        return if (success) {
            ResponseEntity.ok(mapOf(
                "success" to true,
                "message" to "清空设备成功"
            ))
        } else {
            ResponseEntity.ok(mapOf(
                "success" to false,
                "message" to "清空设备失败"
            ))
        }
    }
    
    /**
     * 发送自定义命令
     * 
     * @param id 设备ID
     * @param command 命令码
     * @param data 命令数据（十六进制字符串）
     * @return 操作结果
     */
    @PostMapping("/devices/{id}/command")
    fun sendCommand(
        @PathVariable id: Long,
        @RequestParam command: Int,
        @RequestParam(required = false) data: String?
    ): ResponseEntity<Map<String, Any>> {
        // 创建命令消息
        val commandData = if (data != null && data.isNotEmpty()) {
            hexUtils.hexStringToBytes(data)
        } else {
            ByteArray(0)
        }
        
        val message = sprayProtocolHandler.createStandardMessage(command)
        
        // 发送消息
        val success = sprayService.sendMessage(id, message)
        
        return if (success) {
            ResponseEntity.ok(mapOf(
                "success" to true,
                "message" to "发送命令成功"
            ))
        } else {
            ResponseEntity.ok(mapOf(
                "success" to false,
                "message" to "发送命令失败"
            ))
        }
    }
    
    /**
     * 获取状态文本
     * 
     * @param status 状态码
     * @return 状态文本
     */
    private fun getStatusText(status: Int): String {
        return when (status) {
            SprayConstants.STATUS_OFFLINE -> "离线"
            SprayConstants.STATUS_ONLINE -> "在线"
            SprayConstants.STATUS_SPRAYING -> "喷雾中"
            SprayConstants.STATUS_ERROR -> "故障"
            SprayConstants.STATUS_MAINTENANCE -> "维护中"
            else -> "未知状态"
        }
    }
    
    /**
     * 获取错误文本
     * 
     * @param errorCode 错误码
     * @return 错误文本
     */
    private fun getErrorText(errorCode: Int): String {
        return when (errorCode) {
            SprayConstants.ERROR_NONE -> "无错误"
            SprayConstants.ERROR_WATER_EMPTY -> "水箱空"
            SprayConstants.ERROR_PRESSURE -> "压力异常"
            SprayConstants.ERROR_TEMPERATURE -> "温度过高"
            SprayConstants.ERROR_MOTOR -> "电机故障"
            SprayConstants.ERROR_COMMUNICATION -> "通信错误"
            SprayConstants.ERROR_POWER -> "电源故障"
            SprayConstants.ERROR_SENSOR -> "传感器故障"
            SprayConstants.ERROR_UNKNOWN -> "未知错误"
            else -> "未知错误码"
        }
    }
}