package cn.iocoder.dfy.module.iot.spray.server

import cn.iocoder.dfy.module.iot.spray.protocol.generic.LoggingDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolMsg
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetServer
import io.vertx.core.net.NetServerOptions
import io.vertx.core.net.NetSocket
import io.vertx.kotlin.coroutines.await
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap

/**
 * TCP服务器
 *
 * 基于Vert.x实现的TCP服务器，用于接收客户端连接和处理消息
 *
 * @author lwc
 * @date 2023-07-05
 */
class TcpServer(
    private val vertx: Vertx,
    private val host: String = "0.0.0.0",
    private val port: Int = 9876,
    private val protocolDecoder: ProtocolDecoder,
    private val loggingDecoder: LoggingDecoder,
    private val enableLogging: Boolean = true,
    private val idleTimeout: Int = 300, // 空闲超时时间（秒）
    private val ssl: Boolean = false,
    private val certPath: String = "",
    private val keyPath: String = ""
) {
    private val logger = LoggerFactory.getLogger(TcpServer::class.java)
    private var server: NetServer? = null
    private val clients = ConcurrentHashMap<String, NetSocket>()
    private val scope = CoroutineScope(Dispatchers.IO)

    // 消息处理器
    private var messageHandler: ((ProtocolMsg, NetSocket) -> Unit)? = null

    /**
     * 启动TCP服务器
     *
     * @return 是否成功启动
     */
    suspend fun start(): Boolean {
        return try {
            // 创建服务器选项
            val options = NetServerOptions()
                .setHost(host)
                .setPort(port)
                .setIdleTimeout(idleTimeout)

            // 如果启用SSL，配置SSL选项
            if (ssl && certPath.isNotEmpty() && keyPath.isNotEmpty()) {
                options.setSsl(true)
                    .setKeyCertOptions(io.vertx.core.net.PemKeyCertOptions()
                        .setCertPath(certPath)
                        .setKeyPath(keyPath))
            }

            // 创建服务器
            server = vertx.createNetServer(options)

            // 设置连接处理器
            server?.connectHandler { socket ->
                handleNewConnection(socket)
            }

            // 启动服务器
            server?.listen()?.await()

            logger.info("TCP服务器已启动，监听 $host:$port")
            true
        } catch (e: Exception) {
            logger.error("启动TCP服务器失败", e)
            false
        }
    }

    /**
     * 停止TCP服务器
     *
     * @return 是否成功停止
     */
    suspend fun stop(): Boolean {
        return try {
            // 关闭所有客户端连接
            clients.forEach { (_, socket) ->
                try {
                    socket.close()
                } catch (e: Exception) {
                    logger.error("关闭客户端连接失败", e)
                }
            }
            clients.clear()

            // 关闭服务器
            server?.close()?.await()
            server = null

            logger.info("TCP服务器已停止")
            true
        } catch (e: Exception) {
            logger.error("停止TCP服务器失败", e)
            false
        }
    }

    /**
     * 处理新的客户端连接
     *
     * @param socket 客户端Socket
     */
    private fun handleNewConnection(socket: NetSocket) {
        val remoteAddress = socket.remoteAddress()
        val clientId = "${remoteAddress.host()}:${remoteAddress.port()}"

        logger.info("新客户端连接: $clientId")

        // 存储客户端连接
        clients[clientId] = socket

        // 设置异常处理器
        socket.exceptionHandler { e ->
            logger.error("客户端连接异常: $clientId", e)
        }

        // 设置关闭处理器
        socket.closeHandler {
            logger.info("客户端断开连接: $clientId")
            clients.remove(clientId)
        }

        // 设置消息处理器
        val handler = { buffer: Buffer ->
            // 使用协议解析器处理消息
            protocolDecoder.createParser { msg ->
                // 调用消息处理器
                scope.launch {
                    try {
                        messageHandler?.invoke(msg, socket)
                    } catch (e: Exception) {
                        logger.error("处理消息时出错", e)
                    }
                }
            }.handle(buffer)
        }

        // 如果启用日志记录，使用日志解码器包装处理器
        if (enableLogging) {
            socket.handler(loggingDecoder.createHandler(handler))
        } else {
            socket.handler(handler)
        }
    }

    /**
     * 设置消息处理器
     *
     * @param handler 消息处理函数
     */
    fun setMessageHandler(handler: (ProtocolMsg, NetSocket) -> Unit) {
        this.messageHandler = handler
    }

    /**
     * 获取当前消息处理器
     *
     * @return 消息处理函数
     */
    fun getMessageHandler(): (ProtocolMsg, NetSocket) -> Unit {
        return messageHandler ?: { _, _ -> }
    }

    /**
     * 向指定客户端发送消息
     *
     * @param clientId 客户端ID
     * @param message 要发送的消息
     * @return 是否发送成功
     */
    fun sendMessage(clientId: String, message: ByteArray): Boolean {
        val socket = clients[clientId] ?: return false

        return try {
            socket.write(Buffer.buffer(message))
            true
        } catch (e: Exception) {
            logger.error("发送消息失败: $clientId", e)
            false
        }
    }

    /**
     * 向所有客户端广播消息
     *
     * @param message 要广播的消息
     * @return 成功发送消息的客户端数量
     */
    fun broadcastMessage(message: ByteArray): Int {
        var successCount = 0

        clients.forEach { (clientId, socket) ->
            try {
                socket.write(Buffer.buffer(message))
                successCount++
            } catch (e: Exception) {
                logger.error("向客户端广播消息失败: $clientId", e)
            }
        }

        return successCount
    }

    /**
     * 获取当前连接的客户端数量
     *
     * @return 客户端数量
     */
    fun getClientCount(): Int {
        return clients.size
    }

    /**
     * 获取所有客户端ID列表
     *
     * @return 客户端ID列表
     */
    fun getClientIds(): List<String> {
        return clients.keys.toList()
    }

    /**
     * 检查客户端是否连接
     *
     * @param clientId 客户端ID
     * @return 是否连接
     */
    fun isClientConnected(clientId: String): Boolean {
        return clients.containsKey(clientId)
    }

    /**
     * 获取客户端Socket
     *
     * @param clientId 客户端ID
     * @return 客户端Socket，如果不存在则返回null
     */
    fun getClientSocket(clientId: String): NetSocket? {
        return clients[clientId]
    }

    /**
     * 断开指定客户端连接
     *
     * @param clientId 客户端ID
     * @return 是否成功断开连接
     */
    fun disconnectClient(clientId: String): Boolean {
        val socket = clients[clientId] ?: return false

        return try {
            socket.close()
            true
        } catch (e: Exception) {
            logger.error("断开客户端连接失败: $clientId", e)
            false
        }
    }
}