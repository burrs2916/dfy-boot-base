package cn.iocoder.dfy.module.iot.spray.utils

import cn.iocoder.dfy.module.iot.utils.IotHexUtils
import org.slf4j.LoggerFactory
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * 位操作工具类
 *
 * 用于解析二进制数据，支持大端和小端模式
 *
 * @author lwc
 * @date 2025-07-05
 */
class IotBitOperator {


    companion object {
        private val logger = LoggerFactory.getLogger(IotBitOperator::class.java)

        /**
         * 解析设备发送的数据包
         *
         * 标准格式为63字节的数据包，包含以下信息：
         * - 协议头部 (0-5字节)
         * - 客户端IP (6-9字节)
         * - 客户端MAC (10-15字节)
         * - 设备ID (16-25字节)
         * - 设备类型和其他信息 (26+字节)
         *
         * @param data 原始数据字节数组
         * @return 解析后的设备信息映射
         */
        fun parseData(data: ByteArray): Map<String, Any> {
            try {
                logger.debug("开始解析数据包，长度: ${data.size} 字节")

                // 检查数据长度
                if (data.size < 26) {
                    logger.warn("数据包长度不足，无法解析完整信息: ${data.size} 字节")
                    return mapOf("error" to "数据包长度不足，无法解析完整信息")
                }

                val result = mutableMapOf<String, Any>()

                // 解析协议头部 (前6个字节)
                val header = data.copyOfRange(0, 6)
                result["header"] =IotHexUtils.bytesToHexString(header)

                // 解析客户端IP (6-9字节)
                val ipBytes = data.copyOfRange(6, 10)
                val ip = "${ipBytes[0].toInt() and 0xFF}.${ipBytes[1].toInt() and 0xFF}.${ipBytes[2].toInt() and 0xFF}.${ipBytes[3].toInt() and 0xFF}"
                result["ip"] = ip

                // 解析客户端MAC (10-15字节)
                val macBytes = data.copyOfRange(10, 16)
                val mac = IotHexUtils.bytesToHexString(macBytes, ":")
                result["mac"] = mac

                // 解析设备ID (16-25字节)
                val deviceIdBytes = data.copyOfRange(16, 26)
                val deviceId = String(deviceIdBytes).trim { it <= ' ' }
                result["deviceId"] = deviceId

                // 如果数据包长度足够，解析设备类型 (26字节)
                if (data.size > 26) {
                    val deviceType = data[26].toInt() and 0xFF
                    result["deviceType"] = deviceType

                    // 根据设备类型解析额外信息
                    when (deviceType) {
                        1 -> { // 喷雾设备
                            if (data.size >= 30) {
                                val status = data[27].toInt() and 0xFF
                                val batteryLevel = data[28].toInt() and 0xFF
                                val signalStrength = data[29].toInt() and 0xFF

                                result["status"] = status
                                result["batteryLevel"] = batteryLevel
                                result["signalStrength"] = signalStrength

                                // 解析固件版本 (如果有)
                                if (data.size >= 33) {
                                    val versionMajor = data[30].toInt() and 0xFF
                                    val versionMinor = data[31].toInt() and 0xFF
                                    val versionPatch = data[32].toInt() and 0xFF
                                    result["firmwareVersion"] = "$versionMajor.$versionMinor.$versionPatch"
                                }
                            }
                        }
                        2 -> { // 传感器设备
                            if (data.size >= 34) {
                                val status = data[27].toInt() and 0xFF
                                val batteryLevel = data[28].toInt() and 0xFF
                                val signalStrength = data[29].toInt() and 0xFF

                                // 解析传感器数据
                                val temperature = ByteBuffer.wrap(data, 30, 2).order(ByteOrder.BIG_ENDIAN).short / 10.0
                                val humidity = ByteBuffer.wrap(data, 32, 2).order(ByteOrder.BIG_ENDIAN).short / 10.0

                                result["status"] = status
                                result["batteryLevel"] = batteryLevel
                                result["signalStrength"] = signalStrength
                                result["temperature"] = temperature
                                result["humidity"] = humidity
                            }
                        }
                        else -> {
                            logger.warn("未知的设备类型: $deviceType")
                            result["unknownDeviceType"] = deviceType
                        }
                    }
                }

                // 解析完整的原始数据
                result["rawData"] = IotHexUtils.bytesToHexString(data)

                logger.debug("数据包解析完成: $result")
                return result
            } catch (e: Exception) {
                logger.error("解析数据包时发生错误", e)
                return mapOf("error" to "解析数据包时发生错误: ${e.message}")
            }
        }




        /**
         * 从字节数组中提取指定位置的整数值
         *
         * @param data 字节数组
         * @param offset 起始位置
         * @param length 长度 (1-4)
         * @param bigEndian 是否为大端模式，默认为true
         * @return 整数值
         */
        fun getIntFromBytes(data: ByteArray, offset: Int, length: Int, bigEndian: Boolean = true): Int {
            if (offset < 0 || offset + length > data.size || length < 1 || length > 4) {
                throw IllegalArgumentException("无效的参数: offset=$offset, length=$length, data.size=${data.size}")
            }

            val order = if (bigEndian) ByteOrder.BIG_ENDIAN else ByteOrder.LITTLE_ENDIAN
            val buffer = ByteBuffer.allocate(4).order(order)

            // 填充缓冲区
            if (bigEndian) {
                // 大端模式，高位在前
                for (i in 0 until 4 - length) {
                    buffer.put(0.toByte())
                }
                for (i in 0 until length) {
                    buffer.put(data[offset + i])
                }
            } else {
                // 小端模式，低位在前
                for (i in 0 until length) {
                    buffer.put(data[offset + i])
                }
                for (i in 0 until 4 - length) {
                    buffer.put(0.toByte())
                }
            }

            buffer.flip()
            return buffer.int
        }


        /**
         * 从字节数组中截取子字节数组
         *
         * 用于从原始二进制数据中提取指定范围的字节片段，常用于协议字段解析
         * 例如：从完整数据包中截取协议头部、设备ID等特定字段的字节数组
         *
         * @param b 原始字节数组（源数组）
         * @param off 起始偏移量（从源数组的该位置开始截取，索引从0开始）
         * @param length 截取的长度（需要获取的子数组长度）
         * @return 截取后的子字节数组，长度为length，包含源数组中从off开始的length个字节
         * @throws IndexOutOfBoundsException 如果off为负数、length为负数，或off + length > 源数组长度
         */
        fun subByte(b: ByteArray, off: Int, length: Int): ByteArray {
            // 创建长度为length的新字节数组，用于存储截取结果
            val b1 = ByteArray(length)
            // 利用系统数组拷贝方法高效复制字节
            // 参数含义：源数组、源数组起始位置、目标数组、目标数组起始位置、复制长度
            System.arraycopy(b, off, b1, 0, length)
            // 返回截取后的子数组
            return b1
        }

        /**
         * 将IP地址字节数组转换为字符串格式（如 "192.168.1.1"）
         *
         * @param address 表示IP地址的字节数组，必须是4字节（IPv4）
         * @return 格式化后的IP地址字符串
         * @throws Exception 如果输入字节数组长度不是4，则抛出异常
         */
        fun getStringIPValue(address: ByteArray): String {
            // 验证输入字节数组长度是否为4（IPv4地址固定为4字节）
            if (address.size != 4) {
                throw Exception("无效的IP地址字节数组，长度必须为4")
            }

            // 将每个字节转换为无符号整数（0-255范围）
            val first = address[0].toInt() and 0xFF
            val second = address[1].toInt() and 0xFF
            val third = address[2].toInt() and 0xFF
            val fourth = address[3].toInt() and 0xFF

            // 拼接为"x.x.x.x"格式的IP字符串
            return "$first.$second.$third.$fourth"
        }

        /**
         * 将两字节数组转换为整数（大端模式）
         *
         * 原理：将第一个字节作为高位字节，第二个字节作为低位字节，组合为一个16位整数
         * 例如：字节数组 [0x12, 0x34] 转换为 0x1234 = 4660
         *
         * @param value 长度为2的字节数组，存储待转换的二进制数据
         * @return 转换后的整数（范围 0-65535）
         * @throws IllegalArgumentException 如果输入字节数组长度不是2
         */
        fun twoBytesToInteger(value: ByteArray): Int {
            // 校验输入字节数组长度必须为2，否则抛出异常
            require(value.size == 2) { "字节数组长度必须为2，实际长度：${value.size}" }

            // 将第一个字节转换为无符号整数（高位），左移8位
            val temp0 = value[0].toInt() and 0xFF
            // 将第二个字节转换为无符号整数（低位）
            val temp1 = value[1].toInt() and 0xFF

            // 组合高位和低位，返回结果
            return (temp0 shl 8) + temp1
        }


        /**
         * 从字节数组中提取指定位置的长整数值
         *
         * @param data 字节数组
         * @param offset 起始位置
         * @param length 长度 (1-8)
         * @param bigEndian 是否为大端模式，默认为true
         * @return 长整数值
         */
        fun getLongFromBytes(data: ByteArray, offset: Int, length: Int, bigEndian: Boolean = true): Long {
            if (offset < 0 || offset + length > data.size || length < 1 || length > 8) {
                throw IllegalArgumentException("无效的参数: offset=$offset, length=$length, data.size=${data.size}")
            }

            val order = if (bigEndian) ByteOrder.BIG_ENDIAN else ByteOrder.LITTLE_ENDIAN
            val buffer = ByteBuffer.allocate(8).order(order)

            // 填充缓冲区
            if (bigEndian) {
                // 大端模式，高位在前
                for (i in 0 until 8 - length) {
                    buffer.put(0.toByte())
                }
                for (i in 0 until length) {
                    buffer.put(data[offset + i])
                }
            } else {
                // 小端模式，低位在前
                for (i in 0 until length) {
                    buffer.put(data[offset + i])
                }
                for (i in 0 until 8 - length) {
                    buffer.put(0.toByte())
                }
            }

            buffer.flip()
            return buffer.long
        }

        /**
         * 从字节数组中提取指定位置的浮点数值
         *
         * @param data 字节数组
         * @param offset 起始位置
         * @param bigEndian 是否为大端模式，默认为true
         * @return 浮点数值
         */
        fun getFloatFromBytes(data: ByteArray, offset: Int, bigEndian: Boolean = true): Float {
            if (offset < 0 || offset + 4 > data.size) {
                throw IllegalArgumentException("无效的参数: offset=$offset, data.size=${data.size}")
            }

            val order = if (bigEndian) ByteOrder.BIG_ENDIAN else ByteOrder.LITTLE_ENDIAN
            val buffer = ByteBuffer.allocate(4).order(order)

            for (i in 0 until 4) {
                buffer.put(data[offset + i])
            }

            buffer.flip()
            return buffer.float
        }

        /**
         * 从字节数组中提取指定位置的双精度浮点数值
         *
         * @param data 字节数组
         * @param offset 起始位置
         * @param bigEndian 是否为大端模式，默认为true
         * @return 双精度浮点数值
         */
        fun getDoubleFromBytes(data: ByteArray, offset: Int, bigEndian: Boolean = true): Double {
            if (offset < 0 || offset + 8 > data.size) {
                throw IllegalArgumentException("无效的参数: offset=$offset, data.size=${data.size}")
            }

            val order = if (bigEndian) ByteOrder.BIG_ENDIAN else ByteOrder.LITTLE_ENDIAN
            val buffer = ByteBuffer.allocate(8).order(order)

            for (i in 0 until 8) {
                buffer.put(data[offset + i])
            }

            buffer.flip()
            return buffer.double
        }

        /**
         * 从字节数组中提取指定位置的字符串
         *
         * @param data 字节数组
         * @param offset 起始位置
         * @param length 长度
         * @param charset 字符集，默认为"UTF-8"
         * @return 字符串
         */
        fun getStringFromBytes(data: ByteArray, offset: Int, length: Int, charset: String = "UTF-8"): String {
            if (offset < 0 || offset + length > data.size) {
                throw IllegalArgumentException("无效的参数: offset=$offset, length=$length, data.size=${data.size}")
            }

            return String(data, offset, length, charset(charset))
        }



    }
}