package cn.iocoder.dfy.module.iot.test.controller

import cn.iocoder.dfy.module.iot.test.service.IotTestService
import cn.iocoder.dfy.module.iot.test.utils.DeviceInfo
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.*

/**
 * IoT测试控制器
 * 
 * 提供REST API接口，用于测试IoT功能
 * 
 * @author lwc
 * @date 2023-07-05
 */
@RestController
@RequestMapping("/iot-test")
class IotTestController(private val iotTestService: IotTestService) {
    private val logger = LoggerFactory.getLogger(IotTestController::class.java)
    
    /**
     * 启动TCP服务器
     * 
     * @return 启动结果
     */
    @PostMapping("/tcp/start")
    fun startTcpServer(): Map<String, Any> = runBlocking {
        val success = iotTestService.startTcpServer()
        return@runBlocking mapOf(
            "success" to success,
            "message" to if (success) "TCP服务器启动成功" else "TCP服务器启动失败"
        )
    }
    
    /**
     * 停止TCP服务器
     * 
     * @return 停止结果
     */
    @PostMapping("/tcp/stop")
    fun stopTcpServer(): Map<String, Any> = runBlocking {
        iotTestService.stopTcpServer()
        return@runBlocking mapOf(
            "success" to true,
            "message" to "TCP服务器已停止"
        )
    }
    
    /**
     * 获取TCP服务器状态
     * 
     * @return 服务器状态
     */
    @GetMapping("/tcp/status")
    fun getTcpServerStatus(): Map<String, Any> {
        val clientCount = iotTestService.getClientCount()
        val clientIds = iotTestService.getClientIds()
        
        return mapOf(
            "clientCount" to clientCount,
            "clientIds" to clientIds
        )
    }
    
    /**
     * 向客户端发送消息
     * 
     * @param clientId 客户端ID
     * @param message 消息内容
     * @return 发送结果
     */
    @PostMapping("/tcp/send/{clientId}")
    fun sendMessage(
        @PathVariable clientId: String,
        @RequestBody message: Map<String, Any>
    ): Map<String, Any> {
        val success = iotTestService.sendMessage(clientId, message)
        
        return mapOf(
            "success" to success,
            "message" to if (success) "消息发送成功" else "消息发送失败"
        )
    }
    
    /**
     * 广播消息给所有客户端
     * 
     * @param message 消息内容
     * @return 广播结果
     */
    @PostMapping("/tcp/broadcast")
    fun broadcastMessage(@RequestBody message: Map<String, Any>): Map<String, Any> {
        val count = iotTestService.broadcastMessage(message)
        
        return mapOf(
            "success" to (count > 0),
            "count" to count,
            "message" to "消息已广播给 $count 个客户端"
        )
    }
    
    /**
     * 开始网络扫描
     * 
     * @param cidr CIDR格式的网段表示
     * @param ports 要扫描的端口列表
     * @return 扫描结果
     */
    @PostMapping("/scan/start")
    fun startScan(
        @RequestParam cidr: String,
        @RequestParam ports: String
    ): Map<String, Any> {
        iotTestService.startScanTask(cidr, ports)
        
        return mapOf(
            "success" to true,
            "message" to "扫描任务已启动",
            "cidr" to cidr,
            "ports" to ports
        )
    }
    
    /**
     * 获取已发现的设备列表
     * 
     * @return 设备列表
     */
    @GetMapping("/scan/devices")
    fun getDiscoveredDevices(): List<DeviceInfo> {
        return iotTestService.getDiscoveredDevices()
    }
    
    /**
     * 测试设备连接
     * 
     * @param ip 设备IP地址
     * @param port 设备端口
     * @param message 测试消息
     * @return 测试结果
     */
    @PostMapping("/device/test")
    fun testDeviceConnection(
        @RequestParam ip: String,
        @RequestParam port: Int,
        @RequestParam message: String
    ): Map<String, Any> = runBlocking {
        try {
            val response = iotTestService.testDeviceConnection(ip, port, message)
            
            return@runBlocking mapOf(
                "success" to true,
                "response" to response
            )
        } catch (e: Exception) {
            logger.error("测试设备连接失败", e)
            
            return@runBlocking mapOf(
                "success" to false,
                "error" to e.message
            ) as Map<String, Any>
        }
    }
    
    /**
     * 启动被动扫描模式
     * 
     * @param port 监听端口
     * @return 启动结果
     */
    @PostMapping("/scan/passive")
    fun startPassiveScan(@RequestParam(required = false) port: Int? = null): Map<String, Any> = runBlocking {
        try {
            val serverId = if (port != null) {
                iotTestService.startPassiveScan(port)
            } else {
                iotTestService.startPassiveScan()
            }
            
            return@runBlocking mapOf(
                "success" to true,
                "serverId" to serverId,
                "message" to "被动扫描模式已启动"
            )
        } catch (e: Exception) {
            logger.error("启动被动扫描模式失败", e)
            
            return@runBlocking mapOf(
                "success" to false,
                "error" to e.message
            ) as Map<String, Any>
        }
    }
}