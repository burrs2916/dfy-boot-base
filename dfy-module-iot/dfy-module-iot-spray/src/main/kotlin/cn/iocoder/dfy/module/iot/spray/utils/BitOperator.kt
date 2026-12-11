package cn.iocoder.dfy.module.iot.spray.utils

import java.nio.charset.StandardCharsets
import kotlin.experimental.and
import kotlin.experimental.xor

/**
 * 位操作工具类
 *
 * 提供各种位操作、字节转换和数据处理功能，用于网络通信协议的处理
 *
 * @author lwc
 * @date 2023-07-05
 */
class BitOperator {

    /**
     * 将整数转换为单个字节
     *
     * @param value 整数值
     * @return 转换后的字节
     */
    fun integerTo1Byte(value: Int): Byte {
        return (value and 0xFF).toByte()
    }

    /**
     * 将整数转换为1字节的字节数组
     *
     * @param value 整数值
     * @return 1字节的字节数组
     */
    fun integerTo1Bytes(value: Int): ByteArray {
        return byteArrayOf((value and 0xFF).toByte())
    }

    /**
     * 将整数转换为2字节的字节数组
     *
     * @param value 整数值
     * @return 2字节的字节数组
     */
    fun integerTo2Bytes(value: Int): ByteArray {
        return byteArrayOf(
            ((value ushr 8) and 0xFF).toByte(),
            (value and 0xFF).toByte()
        )
    }

    /**
     * 将整数转换为3字节的字节数组
     *
     * @param value 整数值
     * @return 3字节的字节数组
     */
    fun integerTo3Bytes(value: Int): ByteArray {
        return byteArrayOf(
            ((value ushr 16) and 0xFF).toByte(),
            ((value ushr 8) and 0xFF).toByte(),
            (value and 0xFF).toByte()
        )
    }

    /**
     * 将整数转换为4字节的字节数组
     *
     * @param value 整数值
     * @return 4字节的字节数组
     */
    fun integerTo4Bytes(value: Int): ByteArray {
        return byteArrayOf(
            ((value ushr 24) and 0xFF).toByte(),
            ((value ushr 16) and 0xFF).toByte(),
            ((value ushr 8) and 0xFF).toByte(),
            (value and 0xFF).toByte()
        )
    }

    /**
     * 将字节数组转换为整数
     *
     * @param value 字节数组
     * @return 转换后的整数
     */
    fun byteToInteger(value: ByteArray): Int {
        return when (value.size) {
            1 -> oneByteToInteger(value[0])
            2 -> twoBytesToInteger(value)
            3 -> threeBytesToInteger(value)
            4 -> fourBytesToInteger(value)
            else -> fourBytesToInteger(value)
        }
    }

    /**
     * 将单个字节转换为整数
     *
     * @param value 字节值
     * @return 转换后的整数
     */
    fun oneByteToInteger(value: Byte): Int {
        return value.toInt() and 0xFF
    }

    /**
     * 将2字节的字节数组转换为整数
     *
     * @param value 2字节的字节数组
     * @return 转换后的整数
     */
    fun twoBytesToInteger(value: ByteArray): Int {
        val temp0 = value[0].toInt() and 0xFF
        val temp1 = value[1].toInt() and 0xFF
        return (temp0 shl 8) + temp1
    }

    /**
     * 将3字节的字节数组转换为整数
     *
     * @param value 3字节的字节数组
     * @return 转换后的整数
     */
    fun threeBytesToInteger(value: ByteArray): Int {
        val temp0 = value[0].toInt() and 0xFF
        val temp1 = value[1].toInt() and 0xFF
        val temp2 = value[2].toInt() and 0xFF
        return (temp0 shl 16) + (temp1 shl 8) + temp2
    }

    /**
     * 将4字节的字节数组转换为整数
     *
     * @param value 4字节的字节数组
     * @return 转换后的整数
     */
    fun fourBytesToInteger(value: ByteArray): Int {
        val temp0 = value[0].toInt() and 0xFF
        val temp1 = value[1].toInt() and 0xFF
        val temp2 = value[2].toInt() and 0xFF
        val temp3 = value[3].toInt() and 0xFF
        return (temp0 shl 24) + (temp1 shl 16) + (temp2 shl 8) + temp3
    }

    /**
     * 将4字节的字节数组转换为长整型
     *
     * @param value 4字节的字节数组
     * @return 转换后的长整型
     */
    fun fourBytesToLong(value: ByteArray): Long {
        val temp0 = value[0].toInt() and 0xFF
        val temp1 = value[1].toInt() and 0xFF
        val temp2 = value[2].toInt() and 0xFF
        val temp3 = value[3].toInt() and 0xFF
        return ((temp0.toLong() shl 24) + (temp1 shl 16) + (temp2 shl 8) + temp3)
    }

    /**
     * 将字节数组转换为长整型
     *
     * @param value 字节数组
     * @return 转换后的长整型
     */
    fun bytes2Long(value: ByteArray): Long {
        var result = 0L
        val len = value.size

        for (i in 0 until len) {
            val temp = (len - 1 - i) * 8
            result += if (temp == 0) {
                (value[i].toInt() and 0xFF).toLong()
            } else {
                ((value[i].toInt() and 0xFF).toLong() shl temp)
            }
        }
        return result
    }

    /**
     * 将长整型转换为8字节的字节数组
     *
     * @param value 长整型值
     * @return 8字节的字节数组
     */
    fun longToBytes(value: Long): ByteArray {
        return longToBytes(value, 8)
    }

    /**
     * 将长整型转换为指定长度的字节数组
     *
     * @param value 长整型值
     * @param len 字节数组长度
     * @return 指定长度的字节数组
     */
    fun longToBytes(value: Long, len: Int): ByteArray {
        val result = ByteArray(len)

        for (i in 0 until len) {
            val temp = (len - 1 - i) * 8
            if (temp == 0) {
                result[i] = (result[i].toInt() + (value and 0xFF)).toByte()
            } else {
                result[i] = (result[i].toInt() + ((value ushr temp) and 0xFF)).toByte()
            }
        }
        return result
    }

    /**
     * 生成16字节的随机事务ID
     *
     * @return 16字节的随机事务ID
     */
    fun generateTransactionID(): ByteArray {
        val id = ByteArray(16)
        for (i in 0..7) {
            val randomValue = (Math.random() * 65536.0).toInt()
            System.arraycopy(integerTo2Bytes(randomValue), 0, id, i * 2, 2)
        }
        return id
    }

    /**
     * 将IP地址字符串转换为整数数组
     *
     * @param ip IP地址字符串，如"192.168.1.1"
     * @return 4个整数的数组，表示IP地址的每个部分
     */
    fun getIntIPValue(ip: String): IntArray {
        val sip = ip.split(".")
        if (sip.size != 4) {
            throw IllegalArgumentException("Invalid IP address format")
        }
        return intArrayOf(sip[0].toInt(), sip[1].toInt(), sip[2].toInt(), sip[3].toInt())
    }

    /**
     * 将表示IP地址的字节数组转换为字符串形式
     *
     * @param address 4字节的IP地址
     * @return IP地址字符串，如"192.168.1.1"
     */
    fun getStringIPValue(address: ByteArray): String {
        if (address.size != 4) {
            throw IllegalArgumentException("IP address must be 4 bytes")
        }
        val first = oneByteToInteger(address[0])
        val second = oneByteToInteger(address[1])
        val third = oneByteToInteger(address[2])
        val fourth = oneByteToInteger(address[3])

        return "$first.$second.$third.$fourth"
    }

    /**
     * 连接多个字节数组
     *
     * @param first 第一个字节数组
     * @param rest 其余字节数组
     * @return 连接后的字节数组
     */
    fun concatAll(first: ByteArray, vararg rest: ByteArray?): ByteArray {
        var totalLength = first.size
        for (array in rest) {
            if (array != null) {
                totalLength += array.size
            }
        }

        val result = first.copyOf(totalLength)
        var offset = first.size

        for (array in rest) {
            if (array != null) {
                System.arraycopy(array, 0, result, offset, array.size)
                offset += array.size
            }
        }

        return result
    }

    /**
     * 连接字节数组列表
     *
     * @param arrays 字节数组列表
     * @return 连接后的字节数组
     */
    fun concatAll(arrays: List<ByteArray?>): ByteArray {
        var totalLength = 0
        for (array in arrays) {
            if (array != null) {
                totalLength += array.size
            }
        }

        val result = ByteArray(totalLength)
        var offset = 0

        for (array in arrays) {
            if (array != null) {
                System.arraycopy(array, 0, result, offset, array.size)
                offset += array.size
            }
        }

        return result
    }

    /**
     * 将字节数组转换为浮点数（小端序）
     *
     * @param bs 4字节的字节数组
     * @return 转换后的浮点数
     */
    fun byte2Float(bs: ByteArray): Float {
        return Float.fromBits(
            ((bs[3].toInt() and 0xFF) shl 24) or
                    ((bs[2].toInt() and 0xFF) shl 16) or
                    ((bs[1].toInt() and 0xFF) shl 8) or
                    (bs[0].toInt() and 0xFF)
        )
    }

    /**
     * 将字节数组转换为浮点数（大端序）
     *
     * @param bytes 4字节的字节数组
     * @return 转换后的浮点数
     */
    fun byteBE2Float(bytes: ByteArray): Float {
        var l = bytes[0].toInt() and 0xFF
        l = l or ((bytes[1].toInt() and 0xFF) shl 8)
        l = l or ((bytes[2].toInt() and 0xFF) shl 16)
        l = l or ((bytes[3].toInt() and 0xFF) shl 24)
        return Float.fromBits(l)
    }

    /**
     * 计算JT808协议的校验和
     *
     * @param bs 字节数组
     * @param start 起始索引
     * @param end 结束索引
     * @return 校验和
     */
    fun getCheckSum4JT808(bs: ByteArray, start: Int, end: Int): Int {
        if (start < 0 || end > bs.size) {
            throw ArrayIndexOutOfBoundsException("getCheckSum4JT808 error : index out of bounds(start=$start,end=$end,bytes length=${bs.size})")
        }
        var cs = 0
        for (i in start until end) {
            cs = cs xor (bs[i].toInt() and 0xFF)
        }
        return cs
    }

    /**
     * 获取整数中指定范围的位
     *
     * @param number 整数值
     * @param start 起始位（从0开始）
     * @param end 结束位（从0开始）
     * @return 指定范围的位组成的值
     */
    fun getBitRange(number: Int, start: Int, end: Int): Int {
        if (start < 0) {
            throw IndexOutOfBoundsException("min index is 0,but start = $start")
        }
        if (end >= 32) {
            throw IndexOutOfBoundsException("max index is 31,but end = $end")
        }
        return number.shl(32 - end - 1).ushr(32 - end - 1 + start)
    }

    /**
     * 获取整数中指定位的值
     *
     * @param number 整数值
     * @param index 位索引（从0开始）
     * @return 指定位的值（0或1）
     */
    fun getBitAt(number: Int, index: Int): Int {
        if (index < 0) {
            throw IndexOutOfBoundsException("min index is 0,but $index")
        }
        if (index >= 32) {
            throw IndexOutOfBoundsException("max index is 31,but $index")
        }
        return (1 shl index and number) ushr index
    }

    /**
     * 设置整数中指定位的值为1
     *
     * @param num 整数值
     * @param i 位索引（从0开始）
     * @return 设置后的整数值
     */
    fun setBit(num: Int, i: Int): Int {
        return num or (1 shl i)
    }

    /**
     * 清除整数中指定位的值（设为0）
     *
     * @param num 整数值
     * @param i 位索引（从0开始）
     * @return 清除后的整数值
     */
    fun cliBit(num: Int, i: Int): Int {
        val mask = (1 shl i).inv()
        return num and mask
    }

    /**
     * 将字符串转换为字节数组
     *
     * @param str 字符串
     * @return 字节数组
     */
    fun strToByteArray(str: String?): ByteArray? {
        return str?.toByteArray()
    }

    /**
     * 将字节转换为布尔数组（8位）
     *
     * @param b 字节值
     * @return 8个布尔值的数组
     */
    fun getBooleanArray(b: Byte): ByteArray {
        val array = ByteArray(8)
        var value = b
        for (i in 7 downTo 0) {
            array[i] = (value and 0x01).toByte()
            value = (value.toInt() ushr 1).toByte()
        }
        return array
    }

    /**
     * 从字节数组中提取子数组
     *
     * @param b 源字节数组
     * @param off 起始索引
     * @param length 长度
     * @return 提取的子数组
     */
    fun subByte(b: ByteArray, off: Int, length: Int): ByteArray {
        val b1 = ByteArray(length)
        System.arraycopy(b, off, b1, 0, length)
        return b1
    }

    /**
     * 将字符串转换为字节列表，包含长度信息
     *
     * @param str 字符串
     * @return 字节列表
     */
    fun string2ListByte(str: String?): List<Byte> {
        val contentBytes = mutableListOf<Byte>()
        if (str != null && str.isNotEmpty()) {
            val unicodenameByte = str.toByteArray(Charsets.UTF_8)
            contentBytes.add((unicodenameByte.size / 256).toByte())
            contentBytes.add((unicodenameByte.size % 256).toByte())
            unicodenameByte.forEach { contentBytes.add(it) }
        } else {
            contentBytes.add(0.toByte())
            contentBytes.add(0.toByte())
        }
        return contentBytes
    }

    /**
     * 将连续的整数转换为范围表示的字符串
     * 例如：[1,2,3,5,6,8] -> "1-3,5-6,8"
     *
     * @param num 整数列表
     * @return 范围表示的字符串
     */
    fun continuousConvert(num: List<Int>): String {
        if (num.isEmpty()) return ""

        val result = StringBuilder()
        var i = 0
        while (i < num.size) {
            val start = num[i]
            var end = start

            // 寻找连续序列的结束
            while (i + 1 < num.size && num[i + 1] == num[i] + 1) {
                end = num[i + 1]
                i++
            }

            // 添加到结果
            if (result.isNotEmpty()) {
                result.append(",")
            }

            if (start == end) {
                result.append(start)
            } else {
                result.append("$start-$end")
            }

            i++
        }

        return result.toString()
    }

    /**
     * 将连续的字符串整数转换为范围表示的字符串
     *
     * @param num 字符串整数列表
     * @return 范围表示的字符串
     */
    fun continuousStringConvert(num: List<String>): String {
        return continuousConvert(num.map { it.toInt() })
    }
}