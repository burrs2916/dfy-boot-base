package cn.iocoder.dfy.module.iot.utils

/**
 * 十六进制工具类
 * 
 * 提供字节数组与十六进制字符串之间的转换功能
 * 
 * @author lwc
 * @date 2023-07-05
 */
class IotHexUtils {

    /**
     * 字节数组转十六进制字符串
     *
     * 将二进制字节数组转换为可读的十六进制字符串表示，
     * 每个字节转换为两个十六进制字符，字节之间用空格分隔。
     *
     * @param bytes 要转换的字节数组
     * @return 格式化的十六进制字符串表示
     */
     fun bytesToHex(bytes: ByteArray): String {
        val hexChars = "0123456789ABCDEF".toCharArray()
        val result = StringBuilder(bytes.size * 3)

        for (b in bytes) {
            val v = b.toInt() and 0xFF
            result.append(hexChars[v shr 4])
            result.append(hexChars[v and 0x0F])
            result.append(' ')
        }

        return result.toString().trim()
    }
    
    /**
     * 将十六进制字符串转换为字节数组
     * 
     * @param hexString 十六进制字符串，可以包含空格或其他分隔符
     * @return 字节数组
     * @throws IllegalArgumentException 如果输入的不是有效的十六进制字符串
     */
    fun hexStringToBytes(hexString: String): ByteArray {
        // 移除所有非十六进制字符
        val cleanHexString = hexString.replace(Regex("[^0-9A-Fa-f]"), "")
        
        // 确保字符串长度为偶数
        if (cleanHexString.length % 2 != 0) {
            throw IllegalArgumentException("十六进制字符串长度必须为偶数")
        }
        
        val result = ByteArray(cleanHexString.length / 2)
        
        for (i in result.indices) {
            val index = i * 2
            val highDigit = Character.digit(cleanHexString[index], 16)
            val lowDigit = Character.digit(cleanHexString[index + 1], 16)
            
            if (highDigit == -1 || lowDigit == -1) {
                throw IllegalArgumentException("无效的十六进制字符: ${cleanHexString.substring(index, index + 2)}")
            }
            
            result[i] = ((highDigit shl 4) + lowDigit).toByte()
        }
        
        return result
    }
    
    /**
     * 将单个字节转换为十六进制字符串
     * 
     * @param b 字节值
     * @return 两位十六进制字符串
     */
    fun byteToHexString(b: Byte): String {
        val hexChars = "0123456789ABCDEF".toCharArray()
        val v = b.toInt() and 0xFF
        return "${hexChars[v ushr 4]}${hexChars[v and 0x0F]}"
    }
    
    /**
     * 将十六进制字符串转换为单个字节
     * 
     * @param hexString 两位十六进制字符串
     * @return 字节值
     * @throws IllegalArgumentException 如果输入的不是有效的两位十六进制字符串
     */
    fun hexStringToByte(hexString: String): Byte {
        val cleanHexString = hexString.replace(Regex("[^0-9A-Fa-f]"), "")
        
        if (cleanHexString.length != 2) {
            throw IllegalArgumentException("十六进制字符串必须为两位")
        }
        
        val highDigit = Character.digit(cleanHexString[0], 16)
        val lowDigit = Character.digit(cleanHexString[1], 16)
        
        if (highDigit == -1 || lowDigit == -1) {
            throw IllegalArgumentException("无效的十六进制字符: $cleanHexString")
        }
        
        return ((highDigit shl 4) + lowDigit).toByte()
    }

    companion object {
        /**
         * 将字节数组转换为十六进制字符串
         *
         * @param bytes 字节数组
         * @param separator 分隔符，默认为空格
         * @return 十六进制字符串
         */
        fun bytesToHexString(bytes: ByteArray, separator: String = " "): String {
            val hexChars = "0123456789ABCDEF".toCharArray()
            val result = StringBuilder(bytes.size * (2 + separator.length))

            for (i in bytes.indices) {
                val v = bytes[i].toInt() and 0xFF
                result.append(hexChars[v ushr 4])
                result.append(hexChars[v and 0x0F])
                if (i < bytes.size - 1) {
                    result.append(separator)
                }
            }
            return result.toString()
        }
    }
}