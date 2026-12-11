package cn.iocoder.dfy.module.iot.test.protocol

import io.vertx.core.buffer.Buffer
import org.slf4j.LoggerFactory
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * TPMS协议处理器
 *
 * 该类负责处理TPMS协议消息，
 * 包括命令识别、消息解析和响应生成。
 *
 * @author lwc
 * @date 2023-07-05
 */
class TPMSProtocolHandler {
    private val logger = LoggerFactory.getLogger(TPMSProtocolHandler::class.java)

    // 协议常量
    companion object {
        // 协议头魔数字节（示例）
        val PROTOCOL_MAGIC = byteArrayOf(0x54, 0x50, 0x4D, 0x53) // ASCII码中的"TPMS"

        // 标准消息大小
        const val STANDARD_MESSAGE_SIZE = 63

        // 消息结构偏移量
        const val HEADER_OFFSET = 0
        const val HEADER_SIZE = 6
        const val COMMAND_CODE_OFFSET = 2 // 命令码通常位于头部的第2-3位置
        const val IP_OFFSET = 6
        const val MAC_OFFSET = 10
        const val DEVICE_ID_OFFSET = 16
        const val DEVICE_TYPE_OFFSET = 26
        const val FIRMWARE_VERSION_OFFSET = 28
        const val STATUS_CODE_OFFSET = 32
        const val PAYLOAD_OFFSET = 34
        const val PAYLOAD_SIZE = 25
        const val CHECKSUM_OFFSET = 59
    }

    /**
     * 解析二进制消息并提取命令码
     *
     * @param data 二进制消息数据
     * @return 命令码，如果解析失败则返回null
     */
    fun parseCommandCode(data: ByteArray): Int? {
        if (data.size < HEADER_SIZE) {
            logger.error("消息太短，无法包含有效的头部")
            return null
        }

        try {
            // 命令码通常是头部中的2字节整数
            return ((data[COMMAND_CODE_OFFSET].toInt() and 0xFF) shl 8) or
                    (data[COMMAND_CODE_OFFSET + 1].toInt() and 0xFF)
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
            TPMSConstants.CMD_HEARTBEAT -> createHeartbeatResponse(data)
            TPMSConstants.CMD_GET_DATE -> createDateResponse(data)
            TPMSConstants.CMD_VERSION -> createVersionResponse(data)
            TPMSConstants.CMD_GET_ALL_INFO -> createAllInfoResponse(data)
            TPMSConstants.CMD_GET_RELTIMESTATUS -> createStatusResponse(data)
            // 根据需要添加更多命令处理器
            else -> {
                logger.info("没有针对命令码的特定处理器: $commandCode")
                createGenericResponse(data, commandCode + 1) // 默认：响应命令码加1
            }
        }
    }

    /**
     * 创建心跳响应消息
     */
    private fun createHeartbeatResponse(request: ByteArray): ByteArray {
        return createGenericResponse(request, TPMSConstants.CMD_HEARTBEAT_RE)
    }

    /**
     * 创建日期/时间响应消息
     */
    private fun createDateResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()

        // 设置响应命令码
        setCommandCode(response, TPMSConstants.CMD_GET_DATE_RE)

        // 在负载中添加当前日期/时间
        val now = LocalDateTime.now()
        val dateTimeStr = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))

        // 将日期/时间字符串复制到负载区域（示例实现）
        dateTimeStr.toByteArray().copyInto(response, PAYLOAD_OFFSET, 0,
            minOf(dateTimeStr.length, PAYLOAD_SIZE))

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
        setCommandCode(response, TPMSConstants.CMD_VERSION_RE)

        // 在负载中添加版本信息
        val versionInfo = "1.0.0.0" // 示例版本
        versionInfo.toByteArray().copyInto(response, PAYLOAD_OFFSET, 0,
            minOf(versionInfo.length, PAYLOAD_SIZE))

        // 更新校验和
        updateChecksum(response)

        return response
    }

    /**
     * 创建包含所有设备信息的响应
     */
    private fun createAllInfoResponse(request: ByteArray): ByteArray {
        // 在实际实现中，这将包括全面的设备信息
        // 对于此示例，我们只创建一个通用响应
        return createGenericResponse(request, TPMSConstants.CMD_GET_ALL_INFO + 1)
    }

    /**
     * 创建状态响应消息
     */
    private fun createStatusResponse(request: ByteArray): ByteArray {
        val response = request.copyOf()

        // 设置响应命令码
        setCommandCode(response, TPMSConstants.CMD_GET_RELTIMESTATUS_RE)

        // 示例状态数据：温度、湿度、喷雾状态
        val statusBuffer = ByteBuffer.allocate(PAYLOAD_SIZE)
        statusBuffer.order(ByteOrder.BIG_ENDIAN)

        // 温度：25.5°C（表示为255，即25.5）
        statusBuffer.putShort(0, 255.toShort())

        // 湿度：60%
        statusBuffer.putShort(2, 60.toShort())

        // 喷雾状态：1 = 活动
        statusBuffer.put(4, 1.toByte())

        // 将状态数据复制到负载区域
        statusBuffer.array().copyInto(response, PAYLOAD_OFFSET, 0, PAYLOAD_SIZE)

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
        if (message.size < COMMAND_CODE_OFFSET + 2) return

        message[COMMAND_CODE_OFFSET] = ((commandCode shr 8) and 0xFF).toByte()
        message[COMMAND_CODE_OFFSET + 1] = (commandCode and 0xFF).toByte()
    }

    /**
     * 更新消息的校验和
     *
     * 这是一个简单的示例实现 - 实际校验和会使用
     * 如CRC32、MD5等算法
     */
    private fun updateChecksum(message: ByteArray) {
        if (message.size < CHECKSUM_OFFSET + 4) return

        // 简单校验和：校验和之前所有字节的异或
        var checksum = 0
        for (i in 0 until CHECKSUM_OFFSET) {
            checksum = checksum xor (message[i].toInt() and 0xFF)
        }

        // 将校验和写入消息
        message[CHECKSUM_OFFSET] = ((checksum shr 24) and 0xFF).toByte()
        message[CHECKSUM_OFFSET + 1] = ((checksum shr 16) and 0xFF).toByte()
        message[CHECKSUM_OFFSET + 2] = ((checksum shr 8) and 0xFF).toByte()
        message[CHECKSUM_OFFSET + 3] = (checksum and 0xFF).toByte()
    }

    /**
     * 创建具有指定命令码的标准63字节消息
     *
     * @param commandCode 要使用的命令码
     * @param deviceId 设备ID（可选）
     * @return 格式正确的消息
     */
    fun createStandardMessage(commandCode: Int, deviceId: String = "DEVICE0001"): ByteArray {
        val message = ByteArray(STANDARD_MESSAGE_SIZE)

        // 在头部设置魔数字节
        PROTOCOL_MAGIC.copyInto(message, HEADER_OFFSET)

        // 设置命令码
        setCommandCode(message, commandCode)

        // 设置设备ID
        val deviceIdBytes = deviceId.toByteArray()
        deviceIdBytes.copyInto(message, DEVICE_ID_OFFSET, 0,
            minOf(deviceIdBytes.size, 10)) // 设备ID最多10个字节

        // 设置固件版本（示例：1.0.0.0）
        message[FIRMWARE_VERSION_OFFSET] = 1
        message[FIRMWARE_VERSION_OFFSET + 1] = 0
        message[FIRMWARE_VERSION_OFFSET + 2] = 0
        message[FIRMWARE_VERSION_OFFSET + 3] = 0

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