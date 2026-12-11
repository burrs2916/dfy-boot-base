package cn.iocoder.dfy.module.iot.spray.utils

/**
 * BCD8421编码操作工具类
 * 
 * 用于BCD码与字符串之间的转换
 */
class IotBCD8421Operater {
    
    /**
     * 将BCD码转换为字符串
     * 
     * @param bytes BCD编码的字节数组
     * @return 转换后的字符串
     */
    fun bcd2String(bytes: ByteArray): String {
        val temp = StringBuilder(bytes.size * 2)
        for (i in bytes.indices) {
            // 取字节高4位
            temp.append((bytes[i].toInt() and 0xF0) ushr 4)
            // 取字节低4位
            temp.append(bytes[i].toInt() and 0xF)
        }
        // 如果首位是0，则去除
        return if (temp.toString().substring(0, 1).equals("0", ignoreCase = true)) {
            temp.toString().substring(1)
        } else {
            temp.toString()
        }
    }

    /**
     * 将字符串转换为BCD码
     * 
     * @param str 要转换的字符串
     * @return BCD编码的字节数组
     */
    fun string2Bcd(str: String): ByteArray {
        // 如果字符串长度为奇数，前面补0
        var strTemp = str
        if (strTemp.length % 2 == 1) {
            strTemp = "0$strTemp"
        }

        val ret = ByteArray(strTemp.length / 2)
        val bs = strTemp.toByteArray()
        for (i in ret.indices) {
            // 将ASCII码转换为BCD码
            val high = ascII2Bcd(bs[2 * i])
            val low = ascII2Bcd(bs[2 * i + 1])

            // 合并高4位和低4位
            ret[i] = (high.toInt() shl 4 or low.toInt()).toByte()
        }
        return ret
    }

    /**
     * 将ASCII码转换为BCD码
     * 
     * @param asc ASCII码
     * @return BCD码
     */
    private fun ascII2Bcd(asc: Byte): Byte {
        return when {
            // 数字0-9
            asc >= 48 && asc <= 57 -> (asc - 48).toByte()
            // 大写字母A-F
            asc >= 65 && asc <= 70 -> (asc - 65 + 10).toByte()
            // 小写字母a-f
            asc >= 97 && asc <= 102 -> (asc - 97 + 10).toByte()
            // 默认情况
            else -> (asc - 48).toByte()
        }
    }
}