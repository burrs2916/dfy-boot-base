package cn.iocoder.dfy.module.iot.spray.protocol.spray

/**
 * 喷雾协议常量
 *
 * 定义喷雾协议中使用的各种常量，包括命令码、状态码等
 *
 * @author lwc
 * @date 2023-07-05
 */
object SprayConstants {

    /** 注册命令 */
    const val CMD_REGISTER = 0x000A
    /** 注册响应 */
    const val CMD_REGISTER_RE = 0x800A

    /** 状态上报命令 */
    const val CMD_REPORT_STATUS = 0x000B
    /** 状态上报响应 */
    const val CMD_REPORT_STATUS_RE = 0x800B
    /** 源地址：服务器 */
    const val SRC_SERVER = 0x01
    /** 源地址：客户端 */
    const val SRC_CLIENT = 0x02

    /** 目标地址：服务器 */
    const val DST_SERVER = 0x01
    /** 目标地址：客户端 */
    const val DST_CLIENT = 0x02

    /** 协议魔数 */
    val PROTOCOL_MAGIC = byteArrayOf(0x53, 0x50, 0x52, 0x59) // ASCII码中的"SPRY"

    /** 标准消息大小 */
    const val STANDARD_MESSAGE_SIZE = 63

    /** 心跳命令 */
    const val CMD_HEARTBEAT = 0x0001
    /** 心跳响应 */
    const val CMD_HEARTBEAT_RE = 0x8001

    /** 获取日期命令 */
    const val CMD_GET_DATE = 0x0002
    /** 获取日期响应 */
    const val CMD_GET_DATE_RE = 0x8002

    /** 获取版本命令 */
    const val CMD_VERSION = 0x0003
    /** 获取版本响应 */
    const val CMD_VERSION_RE = 0x8003

    /** 获取所有信息命令 */
    const val CMD_GET_ALL_INFO = 0x0004
    /** 获取所有信息响应 */
    const val CMD_GET_ALL_INFO_RE = 0x8004

    /** 获取实时状态命令 */
    const val CMD_GET_RELTIMESTATUS = 0x0005
    /** 获取实时状态响应 */
    const val CMD_GET_RELTIMESTATUS_RE = 0x8005

    /** 启动喷雾命令 */
    const val CMD_START_SPRAY = 0x0006
    /** 启动喷雾响应 */
    const val CMD_START_SPRAY_RE = 0x8006

    /** 停止喷雾命令 */
    const val CMD_STOP_SPRAY = 0x0007
    /** 停止喷雾响应 */
    const val CMD_STOP_SPRAY_RE = 0x8007

    /** 设置喷雾参数命令 */
    const val CMD_SET_SPRAY_PARAMS = 0x0008
    /** 设置喷雾参数响应 */
    const val CMD_SET_SPRAY_PARAMS_RE = 0x8008

    /** 获取喷雾参数命令 */
    const val CMD_GET_SPRAY_PARAMS = 0x0009
    /** 获取喷雾参数响应 */
    const val CMD_GET_SPRAY_PARAMS_RE = 0x8009

    /** 设备状态：离线 */
    const val STATUS_OFFLINE = 0x00
    /** 设备状态：在线 */
    const val STATUS_ONLINE = 0x01
    /** 设备状态：喷雾中 */
    const val STATUS_SPRAYING = 0x02
    /** 设备状态：故障 */
    const val STATUS_ERROR = 0x03
    /** 设备状态：维护中 */
    const val STATUS_MAINTENANCE = 0x04

    /** 错误码：无错误 */
    const val ERROR_NONE = 0x0000
    /** 错误码：水箱空 */
    const val ERROR_WATER_EMPTY = 0x0001
    /** 错误码：压力异常 */
    const val ERROR_PRESSURE = 0x0002
    /** 错误码：温度过高 */
    const val ERROR_TEMPERATURE = 0x0003
    /** 错误码：电机故障 */
    const val ERROR_MOTOR = 0x0004
    /** 错误码：通信错误 */
    const val ERROR_COMMUNICATION = 0x0005
    /** 错误码：电源故障 */
    const val ERROR_POWER = 0x0006
    /** 错误码：传感器故障 */
    const val ERROR_SENSOR = 0x0007
    /** 错误码：未知错误 */
    const val ERROR_UNKNOWN = 0xFFFF
}