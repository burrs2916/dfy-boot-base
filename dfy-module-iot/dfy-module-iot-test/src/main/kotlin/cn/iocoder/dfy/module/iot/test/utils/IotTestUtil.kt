package cn.iocoder.dfy.module.iot.test.utils

import cn.iocoder.dfy.module.iot.test.processor.DataFormat
import cn.iocoder.dfy.module.iot.test.processor.MessageProcessorConfig
import cn.iocoder.dfy.module.iot.test.server.MessageFormat
import cn.iocoder.dfy.module.iot.test.server.TcpServerConfig
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.net.NetClient
import io.vertx.core.net.NetClientOptions
import io.vertx.core.net.NetSocket
import kotlinx.coroutines.*
import org.slf4j.LoggerFactory
import java.nio.ByteOrder
import java.nio.charset.Charset
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

/**
 * IoT测试工具类
 * 
 * 提供各种测试方法，用于测试TCP服务器、网络扫描等功能
 * 
 * @author lwc
 * @date 2023-07-05
 */
class IotTestUtil {
    companion object {
        private val logger = LoggerFactory.getLogger(IotTestUtil::class.java)
        private val vertx = Vertx.vertx()
        
        /**
         * 测试TCP客户端连接
         * 
         * @param host 服务器主机
         * @param port 服务器端口
         * @param message 要发送的消息
         * @param messageFormat 消息格式
         * @param charset 字符集
         * @param timeout 超时时间(毫秒)
         * @return 服务器响应
         */
        @JvmStatic
        fun testTcpClient(
            host: String,
            port: Int,
            message: String,
            messageFormat: MessageFormat = MessageFormat.RAW,
            charset: String = "UTF-8",
            timeout: Long = 5000
        ): String {
            val future = CompletableFuture<String>()
            
            val options = NetClientOptions()
                .setConnectTimeout(timeout.toInt())
                .setReconnectAttempts(0)
            
            val client = vertx.createNetClient(options)
            
            client.connect(port, host) { result ->
                if (result.succeeded()) {
                    val socket = result.result()
                    
                    // 设置响应处理器
                    socket.handler { buffer ->
                        val response = buffer.toString(Charset.forName(charset))
                        logger.info("收到服务器响应: $response")
                        future.complete(response)
                    }
                    
                    // 设置异常处理器
                    socket.exceptionHandler { e ->
                        logger.error("连接异常", e)
                        future.completeExceptionally(e)
                    }
                    
                    // 设置关闭处理器
                    socket.closeHandler {
                        if (!future.isDone) {
                            future.complete("")
                        }
                    }
                    
                    // 根据消息格式发送消息
                    val buffer = when (messageFormat) {
                        MessageFormat.LENGTH_FIELD -> {
                            val messageBytes = message.toByteArray(Charset.forName(charset))
                            val length = messageBytes.size
                            
                            // 创建包含长度前缀的Buffer
                            val buffer = Buffer.buffer(4 + length)
                            buffer.appendInt(length)
                            buffer.appendBytes(messageBytes)
                            buffer
                        }
                        MessageFormat.DELIMITER -> {
                            val buffer = Buffer.buffer(message.toByteArray(Charset.forName(charset)))
                            buffer.appendString("\r\n")
                            buffer
                        }
                        MessageFormat.FIXED_LENGTH -> {
                            val messageBytes = message.toByteArray(Charset.forName(charset))
                            val buffer = Buffer.buffer(messageBytes)
                            buffer
                        }
                        MessageFormat.RAW -> {
                            Buffer.buffer(message.toByteArray(Charset.forName(charset)))
                        }
                    }
                    
                    // 发送消息
                    socket.write(buffer)
                    
                    // 设置超时
                    vertx.setTimer(timeout) {
                        if (!future.isDone) {
                            future.completeExceptionally(Exception("请求超时"))
                            socket.close()
                        }
                    }
                } else {
                    logger.error("连接失败", result.cause())
                    future.completeExceptionally(result.cause())
                    client.close()
                }
            }
            
            try {
                return future.get(timeout, TimeUnit.MILLISECONDS)
            } catch (e: Exception) {
                logger.error("测试TCP客户端失败", e)
                throw e
            } finally {
                client.close()
            }
        }
        
        /**
         * 创建TCP客户端并保持连接
         * 
         * @param host 服务器主机
         * @param port 服务器端口
         * @param messageHandler 消息处理器
         * @param timeout 连接超时时间(毫秒)
         * @return TCP客户端对象
         */
        @JvmStatic
        fun createTcpClient(
            host: String,
            port: Int,
            messageHandler: (Buffer) -> Unit,
            timeout: Int = 5000
        ): TcpClient {
            val options = NetClientOptions()
                .setConnectTimeout(timeout)
                .setReconnectAttempts(0)
            
            val client = vertx.createNetClient(options)
            val tcpClient = TcpClient(vertx, client, host, port)
            
            client.connect(port, host) { result ->
                if (result.succeeded()) {
                    val socket = result.result()
                    tcpClient.socket = socket
                    
                    // 设置消息处理器
                    socket.handler { buffer ->
                        messageHandler(buffer)
                    }
                    
                    // 设置异常处理器
                    socket.exceptionHandler { e ->
                        logger.error("客户端连接异常", e)
                        tcpClient.isConnected = false
                    }
                    
                    // 设置关闭处理器
                    socket.closeHandler {
                        logger.info("客户端连接关闭")
                        tcpClient.isConnected = false
                    }
                    
                    tcpClient.isConnected = true
                    logger.info("TCP客户端连接成功: $host:$port")
                } else {
                    logger.error("TCP客户端连接失败", result.cause())
                    tcpClient.isConnected = false
                }
            }
            
            return tcpClient
        }
        
        /**
         * 测试网络扫描功能
         * 
         * @param cidr CIDR格式的网段表示
         * @param ports 要扫描的端口列表
         * @param timeout 连接超时时间(毫秒)
         * @param threads 扫描线程数
         * @return 发现的设备列表
         */
        @JvmStatic
        suspend fun testNetworkScan(
            cidr: String,
            ports: List<Int>,
            timeout: Int = 3000,
            threads: Int = 10
        ): List<DeviceInfo> = withContext(Dispatchers.IO) {
            val networkUtils = NetworkUtils(vertx)
            val devices = mutableListOf<DeviceInfo>()
            
            networkUtils.scanNetwork(cidr, ports, timeout, threads) { deviceInfo ->
                devices.add(deviceInfo)
            }
            
            return@withContext devices
        }
        
        /**
         * 测试CIDR解析功能
         * 
         * @param cidr CIDR格式的网段表示
         * @return 解析出的IP地址列表
         */
        @JvmStatic
        fun testCIDRParsing(cidr: String): List<String> {
            val networkUtils = NetworkUtils(vertx)
            return networkUtils.parseCIDR(cidr)
        }
        
        /**
         * 关闭Vertx实例
         */
        @JvmStatic
        fun closeVertx() {
            vertx.close()
        }
    }
    
    /**
     * TCP客户端类
     * 
     * @property vertx Vertx实例
     * @property client NetClient实例
     * @property host 服务器主机
     * @property port 服务器端口
     */
    class TcpClient(
        private val vertx: Vertx,
        private val client: NetClient,
        val host: String,
        val port: Int
    ) {
        var socket: NetSocket? = null
        var isConnected: Boolean = false
        
        /**
         * 发送消息
         * 
         * @param message 要发送的消息
         * @param charset 字符集
         * @return 发送成功返回true，否则返回false
         */
        fun sendMessage(message: String, charset: String = "UTF-8"): Boolean {
            if (!isConnected || socket == null) {
                return false
            }
            
            try {
                val buffer = Buffer.buffer(message.toByteArray(Charset.forName(charset)))
                socket!!.write(buffer)
                return true
            } catch (e: Exception) {
                logger.error("发送消息失败", e)
                return false
            }
        }
        
        /**
         * 发送二进制数据
         * 
         * @param buffer 要发送的二进制数据
         * @return 发送成功返回true，否则返回false
         */
        fun sendBuffer(buffer: Buffer): Boolean {
            if (!isConnected || socket == null) {
                return false
            }
            
            try {
                socket!!.write(buffer)
                return true
            } catch (e: Exception) {
                logger.error("发送二进制数据失败", e)
                return false
            }
        }
        
        /**
         * 关闭连接
         */
        fun close() {
            try {
                socket?.close()
                client.close()
                isConnected = false
            } catch (e: Exception) {
                logger.error("关闭连接失败", e)
            }
        }
    }
}