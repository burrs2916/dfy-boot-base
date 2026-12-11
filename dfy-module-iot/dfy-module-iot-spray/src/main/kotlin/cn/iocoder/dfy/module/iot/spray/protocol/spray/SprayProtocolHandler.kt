package cn.iocoder.dfy.module.iot.spray.protocol.spray

import io.vertx.core.buffer.Buffer
import org.slf4j.LoggerFactory
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * 喷雾协议处理器
 * 
 * 该类负责处理喷雾协议消息，
 * 包括命令识别、消息解析和响应生成。
 * 
 * @author lwc
 * @date 2023-07-05
 */
class SprayProtocolHandler {
    private val logger = LoggerFactory.getLogger(SprayProtocolHandler::class.java)
    
    /**
     * 解析二进制消息并提取命令码
     * 
     * @param data 二进制消息数据
     * @return 命令码，如果解析失败则返回null
     */
    fun parseCommandCode(data: ByteArray): Int? {
        if (data.size < 2) {
            logger.error("消息太短，无法包含有效的命令码")
            return null
        }
        
        try {
            // 命令码通常是消息体中的前2字节整数
            return ((data[0].toInt() and 0xFF) shl 8) or 
                   (data[1].toInt() and 0xFF)
        } catch (e: Exception) {
            logger.error("解析命令码失败", e)
            return null
        }
    }
    
    /**
     * 处理接收到的消息并生成适当的响应
     * 
     * @param data 接收到的二进制消息
     * @return 响应消息，如果不需要响应则返回null
     */
    fun processMessage(data: ByteArray): ByteArray? {
        val commandCode = parseCommandCode(data) ?: return null
        
        return when (commandCode) {
            SprayConstants.CMD_HEARTBEAT -> createHeartbeatResponse(data)
            SprayConstants.CMD_GET_DATE -> createDateResponse(data)
            SprayConstants.CMD_VERSION -> createVersionResponse(data)
            SprayConstants.CMD_GET_ALL_INFO -> createAllInfoResponse(data)
            SprayConstants.CMD_GET_RELTIMESTATUS -> createStatusResponse(data)
            SprayConstants.CMD_START_SPRAY -> createStartSprayResponse(data)
            SprayConstants.CMD_STOP_SPRAY -> createStopSprayResponse(data)
            SprayConstants.CMD_SET_SPRAY_PARAMS -> createSetParamsResponse(data)
            SprayConstants.CMD_GET_SPRAY_PARAMS -> createGetParamsResponse(data)
            // 根据需要添加更多命令处理器
            else -> {
                logger.info("没有针对命令码的特定处理器: $commandCode")
                createGenericResponse(data, commandCode + 0x8000) // 默认：响应命令码为请求命令码 + 0x8000
            }
        }
    }

    /**
     * 创建命令消息
     *
     * @param cmdCode 命令码
     * @param src 源地址
     * @param dst 目标地址
     * @param data 消息数据
     * @return 编码后的命令字节数组
     */
    fun createCommand(cmdCode: Int, src: Int, dst: Int, data: ByteArray): ByteArray {
        val message = ByteArray(SprayConstants.STANDARD_MESSAGE_SIZE)

        // 设置命令码
        setCommandCode(message, cmdCode)

        // 设置源地址和目标地址
        message[2] = src.toByte()
        message[3] = dst.toByte()

        // 复制数据到消息体
        if (data.isNotEmpty()) {
            val maxDataSize = message.size - 8 // 减去头部和校验和的大小
            data.copyInto(message, 4, 0, minOf(data.size, maxDataSize))
        }

        // 更新校验和
        updateChecksum(message)

        return message
    }


    /**
     * 创建心跳响应消息
     */
    private fun createHeartbeatResponse(request: ByteArray): ByteArray {
        return createGenericResponse(request, SprayConstants.CMD_HEARTBEAT_RE)
    }
    
    /**
     * 创建日期/时间响应消息
     */
    private fun createDateResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()
        
        // 设置响应命令码
        setCommandCode(response, SprayConstants.CMD_GET_DATE_RE)
        
        // 在负载中添加当前日期/时间
        val now = LocalDateTime.now()
        val dateTimeStr = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
        
        // 将日期/时间字符串复制到负载区域（从命令码后开始）
        dateTimeStr.toByteArray().copyInto(response, 2, 0, 
            minOf(dateTimeStr.length, response.size - 2))
        
        // 更新校验和
        updateChecksum(response)
        
        return response
    }
    
    /**
     * 创建版本信息响应消息
     */
    private fun createVersionResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()
        
        // 设置响应命令码
        setCommandCode(response, SprayConstants.CMD_VERSION_RE)
        
        // 在负载中添加版本信息
        val versionInfo = "1.0.0.0" // 示例版本
        versionInfo.toByteArray().copyInto(response, 2, 0, 
            minOf(versionInfo.length, response.size - 2))
        
        // 更新校验和
        updateChecksum(response)
        
        return response
    }
    
    /**
     * 创建包含所有设备信息的响应
     */
    private fun createAllInfoResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()
        
        // 设置响应命令码
        setCommandCode(response, SprayConstants.CMD_GET_ALL_INFO_RE)
        
        // 创建设备信息缓冲区
        val infoBuffer = ByteBuffer.allocate(response.size - 2)
        infoBuffer.order(ByteOrder.BIG_ENDIAN)
        
        // 设备状态：在线
        infoBuffer.put(0, SprayConstants.STATUS_ONLINE.toByte())
        
        // 错误码：无错误
        infoBuffer.putShort(1, SprayConstants.ERROR_NONE.toShort())
        
        // 设备型号
        val modelStr = "SPRAY-2000"
        val modelBytes = modelStr.toByteArray()
        for (i in modelBytes.indices) {
            if (i < 16) { // 最多16字节的型号
                infoBuffer.put(3 + i, modelBytes[i])
            }
        }
        
        // 固件版本
        infoBuffer.put(19, 1) // 主版本
        infoBuffer.put(20, 0) // 次版本
        infoBuffer.put(21, 0) // 修订版本
        infoBuffer.put(22, 0) // 构建版本
        
        // 运行时间（小时）
        infoBuffer.putInt(23, 1024) // 示例：1024小时
        
        // 水箱容量百分比
        infoBuffer.put(27, 75) // 示例：75%
        
        // 将信息复制到响应中
        infoBuffer.array().copyInto(response, 2, 0, minOf(infoBuffer.capacity(), response.size - 2))
        
        // 更新校验和
        updateChecksum(response)
        
        return response
    }
    
    /**
     * 创建状态响应消息
     */
    private fun createStatusResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()
        
        // 设置响应命令码
        setCommandCode(response, SprayConstants.CMD_GET_RELTIMESTATUS_RE)
        
        // 示例状态数据：温度、湿度、喷雾状态
        val statusBuffer = ByteBuffer.allocate(response.size - 2)
        statusBuffer.order(ByteOrder.BIG_ENDIAN)
        
        // 设备状态：喷雾中
        statusBuffer.put(0, SprayConstants.STATUS_SPRAYING.toByte())
        
        // 错误码：无错误
        statusBuffer.putShort(1, SprayConstants.ERROR_NONE.toShort())
        
        // 温度：25.5°C（表示为255，即25.5）
        statusBuffer.putShort(3, 255.toShort())
        
        // 湿度：60%
        statusBuffer.putShort(5, 60.toShort())
        
        // 水箱容量百分比
        statusBuffer.put(7, 75) // 示例：75%
        
        // 喷雾强度：50%
        statusBuffer.put(8, 50)
        
        // 喷雾时间（秒）
        statusBuffer.putInt(9, 3600) // 示例：已喷雾1小时
        
        // 将状态数据复制到响应中
        statusBuffer.array().copyInto(response, 2, 0, minOf(statusBuffer.capacity(), response.size - 2))
        
        // 更新校验和
        updateChecksum(response)
        
        return response
    }
    
    /**
     * 创建启动喷雾响应消息
     */
    private fun createStartSprayResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()
        
        // 设置响应命令码
        setCommandCode(response, SprayConstants.CMD_START_SPRAY_RE)
        
        // 设置响应状态：成功
        response[2] = 0x01
        
        // 更新校验和
        updateChecksum(response)
        
        return response
    }
    
    /**
     * 创建停止喷雾响应消息
     */
    private fun createStopSprayResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()
        
        // 设置响应命令码
        setCommandCode(response, SprayConstants.CMD_STOP_SPRAY_RE)
        
        // 设置响应状态：成功
        response[2] = 0x01
        
        // 更新校验和
        updateChecksum(response)
        
        return response
    }
    
    /**
     * 创建设置参数响应消息
     */
    private fun createSetParamsResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()
        
        // 设置响应命令码
        setCommandCode(response, SprayConstants.CMD_SET_SPRAY_PARAMS_RE)
        
        // 设置响应状态：成功
        response[2] = 0x01
        
        // 更新校验和
        updateChecksum(response)
        
        return response
    }
    
    /**
     * 创建获取参数响应消息
     */
    private fun createGetParamsResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()
        
        // 设置响应命令码
        setCommandCode(response, SprayConstants.CMD_GET_SPRAY_PARAMS_RE)
        
        // 创建参数缓冲区
        val paramsBuffer = ByteBuffer.allocate(response.size - 2)
        paramsBuffer.order(ByteOrder.BIG_ENDIAN)
        
        // 喷雾强度：50%
        paramsBuffer.put(0, 50)
        
        // 喷雾间隔（秒）
        paramsBuffer.putShort(1, 300.toShort()) // 示例：5分钟
        
        // 喷雾持续时间（秒）
        paramsBuffer.putShort(3, 60.toShort()) // 示例：1分钟
        
        // 温度阈值（表示为255，即25.5°C）
        paramsBuffer.putShort(5, 255.toShort())
        
        // 湿度阈值：40%
        paramsBuffer.putShort(7, 40.toShort())
        
        // 自动模式：开启
        paramsBuffer.put(9, 1)
        
        // 将参数数据复制到响应中
        paramsBuffer.array().copyInto(response, 2, 0, minOf(paramsBuffer.capacity(), response.size - 2))
        
        // 更新校验和
        updateChecksum(response)
        
        return response
    }
    
    /**
     * 通过修改命令码创建通用响应
     */
    private fun createGenericResponse(request: ByteArray, responseCommandCode: Int): ByteArray {
        val response = request.copyOf()
        
        // 设置响应命令码
        setCommandCode(response, responseCommandCode)
        
        // 更新校验和
        updateChecksum(response)
        
        return response
    }
    
    /**
     * 在消息中设置命令码
     */
    private fun setCommandCode(message: ByteArray, commandCode: Int) {
        if (message.size < 2) return
        
        message[0] = ((commandCode shr 8) and 0xFF).toByte()
        message[1] = (commandCode and 0xFF).toByte()
    }
    
    /**
     * 更新消息的校验和
     * 
     * 这是一个简单的示例实现 - 实际校验和会使用
     * 如CRC32、MD5等算法
     */
    private fun updateChecksum(message: ByteArray) {
        if (message.size < 4) return
        
        // 简单校验和：所有字节的异或
        var checksum = 0
        for (i in 0 until message.size - 4) {
            checksum = checksum xor (message[i].toInt() and 0xFF)
        }
        
        // 将校验和写入消息末尾
        message[message.size - 4] = ((checksum shr 24) and 0xFF).toByte()
        message[message.size - 3] = ((checksum shr 16) and 0xFF).toByte()
        message[message.size - 2] = ((checksum shr 8) and 0xFF).toByte()
        message[message.size - 1] = (checksum and 0xFF).toByte()
    }
    
    /**
     * 创建具有指定命令码的标准消息
     * 
     * @param commandCode 要使用的命令码
     * @param deviceId 设备ID（可选）
     * @return 格式正确的消息
     */
    fun createStandardMessage(commandCode: Int, deviceId: String = "SPRAY0001"): ByteArray {
        val message = ByteArray(SprayConstants.STANDARD_MESSAGE_SIZE)
        
        // 设置命令码
        setCommandCode(message, commandCode)
        
        // 设置设备ID
        val deviceIdBytes = deviceId.toByteArray()
        deviceIdBytes.copyInto(message, 2, 0, 
            minOf(deviceIdBytes.size, 10)) // 设备ID最多10个字节
        
        // 更新校验和
        updateChecksum(message)
        
        return message
    }
    
    /**
     * 将消息转换为Vert.x Buffer用于网络传输
     */
    fun messageToBuffer(message: ByteArray): Buffer {
        return Buffer.buffer(message)
    }
}