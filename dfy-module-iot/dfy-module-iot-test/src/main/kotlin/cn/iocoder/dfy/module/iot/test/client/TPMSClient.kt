package cn.iocoder.dfy.module.iot.test.client

import cn.iocoder.dfy.module.iot.test.protocol.TPMSConstants
import cn.iocoder.dfy.module.iot.test.protocol.TPMSProtocolHandler
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetClient
import io.vertx.core.net.NetClientOptions
import io.vertx.core.net.NetSocket
import io.vertx.kotlin.coroutines.await
import io.vertx.kotlin.coroutines.coAwait
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * TPMS客户端
 *
 * TPMS协议的客户端实现，可以连接到服务器，
 * 发送命令并处理响应。
 *
 * @author lwc
 * @date 2023-07-05
 */
class TPMSClient(
    private val vertx: Vertx,
    private val host: String,
    private val port: Int,
    private val deviceId: String = "DEVICE0001"
) {
    private val logger = LoggerFactory.getLogger(TPMSClient::class.java)
    private val protocolHandler = TPMSProtocolHandler()
    private var client: NetClient? = null
    private var socket: NetSocket? = null
    private var connected = false
    private var heartbeatJob: Long? = null

    // 响应跟踪
    private val requestIdCounter = AtomicInteger(1)
    private val pendingRequests = ConcurrentHashMap<Int, CompletableFuture<ByteArray>>()

    /**
     * 连接到服务器
     *
     * @return 如果连接成功则返回true，否则返回false
     */
    suspend fun connect(): Boolean {
        if (connected) {
            logger.info("已经连接到 $host:$port")
            return true
        }

        try {
            val options = NetClientOptions()
                .setConnectTimeout(5000)
                .setReconnectAttempts(3)
                .setReconnectInterval(2000)

            client = vertx.createNetClient(options)
            socket = client?.connect(port, host)?.coAwait()

            socket?.handler { buffer ->
                handleResponse(buffer.bytes)
            }

            socket?.exceptionHandler { e ->
                logger.error("套接字错误", e)
                disconnect()
            }

            socket?.closeHandler {
                logger.info("套接字已关闭")
                connected = false
                stopHeartbeat()
            }

            connected = true
            logger.info("已连接到 $host:$port")

            // 启动心跳
            startHeartbeat()

            return true
        } catch (e: Exception) {
            logger.error("连接到 $host:$port 失败", e)
            disconnect()
            return false
        }
    }

    /**
     * 断开与服务器的连接
     */
    fun disconnect() {
        stopHeartbeat()

        socket?.close()
        socket = null

        client?.close()
        client = null

        connected = false
        logger.info("已断开与 $host:$port 的连接")

        // 以错误完成所有待处理的请求
        pendingRequests.forEach { (id, future) ->
            future.completeExceptionally(Exception("连接已关闭"))
        }
        pendingRequests.clear()
    }

    /**
     * 开始发送定期心跳
     */
    private fun startHeartbeat() {
        if (heartbeatJob != null) return

        heartbeatJob = vertx.setPeriodic(30000) { // 30秒
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    sendHeartbeat()
                } catch (e: Exception) {
                    logger.error("发送心跳失败", e)
                }
            }
        }
    }

    /**
     * 停止发送心跳
     */
    private fun stopHeartbeat() {
        heartbeatJob?.let {
            vertx.cancelTimer(it)
            heartbeatJob = null
        }
    }

    /**
     * 发送心跳消息
     *
     * @return 来自服务器的响应
     */
    suspend fun sendHeartbeat(): ByteArray? {
        return sendCommand(TPMSConstants.CMD_HEARTBEAT)
    }

    /**
     * 查询服务器当前时间
     *
     * @return 来自服务器的响应
     */
    suspend fun queryTime(): ByteArray? {
        return sendCommand(TPMSConstants.CMD_GET_DATE)
    }

    /**
     * 查询服务器版本信息
     *
     * @return 来自服务器的响应
     */
    suspend fun queryVersion(): ByteArray? {
        return sendCommand(TPMSConstants.CMD_VERSION)
    }

    /**
     * 查询服务器设备状态
     *
     * @return 来自服务器的响应
     */
    suspend fun queryStatus(): ByteArray? {
        return sendCommand(TPMSConstants.CMD_GET_RELTIMESTATUS)
    }

    /**
     * 向服务器发送命令
     *
     * @param commandCode 要发送的命令码
     * @param payload 可选的负载数据
     * @return 来自服务器的响应，如果请求失败则返回null
     */
    suspend fun sendCommand(commandCode: Int, payload: ByteArray? = null): ByteArray? {
        if (!connected) {
            logger.error("未连接到服务器")
            return null
        }

        try {
            // 创建消息
            val message = protocolHandler.createStandardMessage(commandCode, deviceId)

            // 如果提供了负载，则添加负载
            if (payload != null && payload.isNotEmpty()) {
                // 在实际实现中，我们会将负载复制到消息中
                // 对于此示例，我们将只使用标准消息
            }

            // 生成请求ID
            val requestId = requestIdCounter.getAndIncrement()

            // 创建一个future来接收响应
            val responseFuture = CompletableFuture<ByteArray>()
            pendingRequests[requestId] = responseFuture

            // 发送消息
            socket?.write(Buffer.buffer(message))
            logger.debug("已发送命令 $commandCode，请求ID为 $requestId")

            // 等待响应，设置超时
            try {
                return responseFuture.get(10, TimeUnit.SECONDS)
            } catch (e: Exception) {
                logger.error("等待命令 $commandCode 的响应超时或出错", e)
                pendingRequests.remove(requestId)
                return null
            }
        } catch (e: Exception) {
            logger.error("发送命令 $commandCode 失败", e)
            return null
        }
    }

    /**
     * 处理来自服务器的响应
     *
     * @param data 响应数据
     */
    private fun handleResponse(data: ByteArray) {
        try {
            val commandCode = protocolHandler.parseCommandCode(data)
            if (commandCode == null) {
                logger.error("无法从响应中解析命令码")
                return
            }

            logger.debug("收到命令码为 $commandCode 的响应")

            // 查找与此响应匹配的待处理请求
            // 在实际实现中，我们会基于某种关联ID进行匹配
            // 对于此示例，我们将只完成最早的待处理请求
            if (pendingRequests.isNotEmpty()) {
                val oldestEntry = pendingRequests.entries.firstOrNull()
                oldestEntry?.let {
                    pendingRequests.remove(it.key)
                    it.value.complete(data)
                }
            }
        } catch (e: Exception) {
            logger.error("处理响应时出错", e)
        }
    }

    /**
     * 检查客户端是否已连接
     *
     * @return 如果已连接则返回true，否则返回false
     */
    fun isConnected(): Boolean {
        return connected
    }
}