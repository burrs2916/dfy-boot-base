package cn.iocoder.dfy.module.iot.spray.server

import cn.iocoder.dfy.module.iot.spray.repository.DeviceRepository
import io.vertx.core.Vertx
import io.vertx.core.net.NetSocket
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

/**
 * 通道管理器
 *
 * 管理设备连接并维护设备标识符与通道之间的映射关系。
 * 处理连接生命周期事件，如连接建立和终止。
 *
 * 基于 Vertx 实现，提供设备连接管理功能。
 *
 * @author lwc
 * @date 2023-07-05
 */
@Component
class ChannelManager(
    private val vertx: Vertx,
    private val deviceRepository: DeviceRepository
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    /**
     * 设备ID到NetSocket的映射
     */
    private val socketMap = ConcurrentHashMap<String, NetSocket>()

    /**
     * 为设备添加通道
     *
     * @param deviceId 设备标识符
     * @param socket 通道对象（在Vertx实现中应该是NetSocket）
     * @return 如果通道被添加则返回true，否则返回false
     */
    fun add(deviceId: String, socket: Any): Boolean {
        // 获取设备的NetSocket
        val netSocket = when (socket) {
            is NetSocket -> socket
            else -> {
                logger.error("不支持的通道类型: ${socket.javaClass.name}")
                return false
            }
        }

        // 如果设备已经有一个连接，关闭它
        val oldSocket = socketMap.put(deviceId, netSocket)
        if (oldSocket != null) {
            logger.info("替换设备现有连接: $deviceId")
            try {
                oldSocket.close()
            } catch (e: Exception) {
                logger.error("关闭旧连接失败: $deviceId", e)
            }
        }

        // 设置关闭处理器
        netSocket.closeHandler {
            if (socketMap[deviceId] == netSocket) {
                logger.info("设备断开连接: $deviceId")
                socketMap.remove(deviceId)

                // 更新设备状态为离线
                updateDeviceStatus(deviceId, false)
            }
        }

        // 更新设备状态为在线
        updateDeviceStatus(deviceId, true)

        return true
    }

    /**
     * 移除设备的通道
     *
     * @param deviceId 设备标识符
     * @return 如果通道被移除则返回true，否则返回false
     */
    fun remove(deviceId: String): Boolean {
        val socket = socketMap.remove(deviceId)

        if (socket != null) {
            try {
                socket.close()
                return true
            } catch (e: Exception) {
                logger.error("关闭连接失败: $deviceId", e)
            }
        }

        return false
    }

    /**
     * 获取设备的通道
     *
     * @param deviceId 设备标识符
     * @return 设备通道，如果未找到则返回null
     */
    fun get(deviceId: String): NetSocket? {
        return socketMap[deviceId]
    }

    /**
     * 获取所有已连接的通道
     *
     * @return 通道列表
     */
    fun getChannelGroup(): List<NetSocket> {
        return socketMap.values.toList()
    }

    /**
     * 检查设备是否已连接
     *
     * @param deviceId 设备标识符
     * @return 如果设备已连接则返回true，否则返回false
     */
    fun isConnected(deviceId: String): Boolean {
        return socketMap.containsKey(deviceId)
    }

    /**
     * 获取已连接设备的数量
     *
     * @return 已连接设备的数量
     */
    fun getConnectedCount(): Int {
        return socketMap.size
    }

    /**
     * 获取所有已连接设备的ID
     *
     * @return 已连接设备ID的集合
     */
    fun getConnectedDevices(): Set<String> {
        return socketMap.keys
    }

    /**
     * 向指定设备发送消息
     *
     * @param deviceId 设备标识符
     * @param message 消息内容
     * @return 是否发送成功
     */
    fun sendMessage(deviceId: String, message: ByteArray): Boolean {
        val socket = socketMap[deviceId] ?: return false

        return try {
            socket.write(io.vertx.core.buffer.Buffer.buffer(message))
            true
        } catch (e: Exception) {
            logger.error("发送消息失败: $deviceId", e)
            false
        }
    }

    /**
     * 向所有设备广播消息
     *
     * @param message 消息内容
     * @return 成功发送的设备数量
     */
    fun broadcastMessage(message: ByteArray): Int {
        var successCount = 0
        val buffer = io.vertx.core.buffer.Buffer.buffer(message)

        socketMap.forEach { (deviceId, socket) ->
            try {
                socket.write(buffer)
                successCount++
            } catch (e: Exception) {
                logger.error("向设备广播消息失败: $deviceId", e)
            }
        }

        return successCount
    }

    /**
     * 更新设备状态
     *
     * @param deviceId 设备标识符
     * @param online 是否在线
     */
    private fun updateDeviceStatus(deviceId: String, online: Boolean) {
        // 查找设备
        val deviceOptional = deviceRepository.findByDeviceCode(deviceId)
        if (!deviceOptional.isPresent) {
            return
        }

        val device = deviceOptional.get()

        // 更新状态
        if (online) {
            // 如果设备当前是离线状态，更新为在线状态
            if (device.status == 0) {
                device.status = 1 // 在线
                deviceRepository.save(device)
                logger.info("设备状态更新为在线: $deviceId")
            }
        } else {
            // 更新为离线状态
            device.status = 0 // 离线
            deviceRepository.save(device)
            logger.info("设备状态更新为离线: $deviceId")
        }
    }
}
