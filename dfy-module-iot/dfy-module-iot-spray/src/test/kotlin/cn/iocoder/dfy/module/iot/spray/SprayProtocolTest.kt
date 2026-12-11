package cn.iocoder.dfy.module.iot.spray

import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolDecoder
import cn.iocoder.dfy.module.iot.spray.protocol.generic.ProtocolEncoder
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayConstants
import cn.iocoder.dfy.module.iot.spray.protocol.spray.SprayProtocolHandler
import cn.iocoder.dfy.module.iot.spray.utils.HexUtils
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.slf4j.LoggerFactory

/**
 * 喷雾协议测试
 * 
 * 测试喷雾协议的编码、解码和处理功能
 * 
 * @author lwc
 * @date 2023-07-05
 */
class SprayProtocolTest {
    
    private val logger = LoggerFactory.getLogger(SprayProtocolTest::class.java)
    private lateinit var protocolHandler: SprayProtocolHandler
    private lateinit var protocolEncoder: ProtocolEncoder
    private lateinit var protocolDecoder: ProtocolDecoder
    private lateinit var hexUtils: HexUtils
    
    @Before
    fun setUp() {
        protocolHandler = SprayProtocolHandler()
        protocolEncoder = ProtocolEncoder()
        protocolDecoder = ProtocolDecoder()
        hexUtils = HexUtils()
    }
    
    /**
     * 测试基本协议消息创建和解析
     */
    @Test
    fun testProtocolBasics() {
        // 创建带有心跳命令的标准消息
        val heartbeatMsg = protocolHandler.createStandardMessage(SprayConstants.CMD_HEARTBEAT)
        
        // 解析命令码
        val commandCode = protocolHandler.parseCommandCode(heartbeatMsg)
        
        // 验证命令码是否正确设置和解析
        assertNotNull(commandCode)
        assertEquals(SprayConstants.CMD_HEARTBEAT, commandCode)
        
        // 创建对心跳的响应
        val response = protocolHandler.processMessage(heartbeatMsg)
        
        // 验证是否创建了响应
        assertNotNull(response)
        
        // 解析响应命令码
        val responseCode = response?.let { protocolHandler.parseCommandCode(it) }
        
        // 验证响应是否具有正确的命令码
        assertNotNull(responseCode)
        assertEquals(SprayConstants.CMD_HEARTBEAT_RE, responseCode)
    }
    
    /**
     * 测试协议编码和解码
     */
    @Test
    fun testProtocolEncodeDecode() {
        // 创建协议消息
        val msg = protocolEncoder.createMessage(
            byteArrayOf(
                (SprayConstants.CMD_HEARTBEAT shr 8).toByte(),
                SprayConstants.CMD_HEARTBEAT.toByte()
            )
        )
        
        // 编码消息
        val encoded = protocolEncoder.encode(msg)
        assertNotNull(encoded)
        
        // 解码消息
        val decoded = encoded?.let { protocolDecoder.decode(it) }
        assertNotNull(decoded)
        
        // 验证解码后的消息
        if (decoded != null) {
            assertEquals(msg.body.size, decoded.body.size)
        }
        if (decoded != null) {
            assertTrue(msg.body.contentEquals(decoded.body))
        }
    }
    
    /**
     * 测试各种命令的处理
     */
    @Test
    fun testCommandProcessing() {
        // 测试心跳命令
        testCommand(SprayConstants.CMD_HEARTBEAT, SprayConstants.CMD_HEARTBEAT_RE)
        
        // 测试获取日期命令
        testCommand(SprayConstants.CMD_GET_DATE, SprayConstants.CMD_GET_DATE_RE)
        
        // 测试获取版本命令
        testCommand(SprayConstants.CMD_VERSION, SprayConstants.CMD_VERSION_RE)
        
        // 测试获取所有信息命令
        testCommand(SprayConstants.CMD_GET_ALL_INFO, SprayConstants.CMD_GET_ALL_INFO_RE)
        
        // 测试获取状态命令
        testCommand(SprayConstants.CMD_GET_RELTIMESTATUS, SprayConstants.CMD_GET_RELTIMESTATUS_RE)
        
        // 测试启动喷雾命令
        testCommand(SprayConstants.CMD_START_SPRAY, SprayConstants.CMD_START_SPRAY_RE)
        
        // 测试停止喷雾命令
        testCommand(SprayConstants.CMD_STOP_SPRAY, SprayConstants.CMD_STOP_SPRAY_RE)
    }
    
    /**
     * 测试特定命令的处理
     */
    private fun testCommand(commandCode: Int, expectedResponseCode: Int) {
        // 创建命令消息
        val commandMsg = protocolHandler.createStandardMessage(commandCode)
        
        // 处理命令
        val response = protocolHandler.processMessage(commandMsg)
        assertNotNull(response)
        
        // 解析响应命令码
        val responseCode = response?.let { protocolHandler.parseCommandCode(it) }
        assertNotNull(responseCode)
        
        // 验证响应命令码
        assertEquals(expectedResponseCode, responseCode)
    }
    
    /**
     * 测试十六进制工具类
     */
    @Test
    fun testHexUtils() {
        val original = byteArrayOf(0x01, 0x02, 0x03, 0xFF.toByte())
        
        // 转换为十六进制字符串
        val hexString = hexUtils.bytesToHexString(original)
        assertEquals("01 02 03 FF", hexString)
        
        // 转换回字节数组
        val converted = hexUtils.hexStringToBytes(hexString)
        assertTrue(original.contentEquals(converted))
    }
}