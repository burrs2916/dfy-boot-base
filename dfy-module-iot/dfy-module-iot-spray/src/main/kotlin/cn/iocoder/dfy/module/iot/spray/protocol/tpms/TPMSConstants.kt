package cn.iocoder.dfy.module.iot.spray.protocol.tpms

/**
 * TPMS 协议常量
 *
 * 定义喷雾监控系统(TPMS)协议中使用的各种命令码常量
 * 从原始系统中提取，保持命令码值的一致性，确保与现有设备的兼容性
 *
 * @author lwc
 * @date 2023-07-05
 */
object TPMSConstants {
    /** TCP客户端空闲超时时间（分钟） */
    var tcp_client_idle_minutes = 30

    /** 基础命令 - 获取日期 */
    const val CMD_GET_DATE = 290
    /** 基础命令 - 获取日期响应 */
    const val CMD_GET_DATE_RE = 291

    /** 基础命令 - 获取版本 */
    const val CMD_VERSION = 292
    /** 基础命令 - 获取版本响应 */
    const val CMD_VERSION_RE = 293
    /** 基础命令 - 获取版本二次响应 */
    const val CMD_VERSION_RE_RE = 640

    /** 基础命令 - 心跳 */
    const val CMD_HEARTBEAT = 295
    /** 基础命令 - 心跳响应 */
    const val CMD_HEARTBEAT_RE = 294

    /** 基础命令 - 更新软件 */
    const val CMD_UPDATE_SOFTWARE = 53
    /** 基础命令 - 更新响应 */
    const val CMD_UPDATE_RE = 97

    /** 信息查询 - 获取所有信息 */
    const val CMD_GET_ALL_INFO = 1541

    /** 中心信息 - 获取中心基础信息 */
    const val CMD_GET_CENTERBASEINFO = 1542
    /** 中心信息 - 设置中心基础信息 */
    const val CMD_SET_CENTERBASEINFO = 1543
    /** 中心信息 - 设置中心基础信息响应 */
    const val CMD_SET_CENTERBASEINFO_RE = 1544

    /** 分配器信息 - 获取分配器基础信息 */
    const val CMD_GET_DISTRACTBASEINFO = 1545
    /** 分配器信息 - 设置分配器基础信息 */
    const val CMD_SET_DISTRACTBASEINFO = 1546
    /** 分配器信息 - 设置分配器基础信息响应 */
    const val CMD_SET_DISTRACTBASEINFO_RE = 1547
    /** 分配器信息 - 删除分配器基础信息 */
    const val CMD_DEL_DISTRACTBASEINFO = 1548
    /** 分配器信息 - 删除分配器基础信息响应 */
    const val CMD_DEL_DISTRACTBASEINFO_RE = 1549

    /** 传感器信息 - 获取传感器基础信息 */
    const val CMD_GET_SENSORBASEINFO = 1550
    /** 传感器信息 - 设置传感器基础信息 */
    const val CMD_SET_SENSORBASEINFO = 1551
    /** 传感器信息 - 设置传感器基础信息响应 */
    const val CMD_SET_SENSORBASEINFO_RE = 1552
    /** 传感器信息 - 删除传感器基础信息 */
    const val CMD_DEL_SENSORBASEINFO = 1553
    /** 传感器信息 - 删除传感器基础信息响应 */
    const val CMD_DEL_SENSORBASEINFO_RE = 1554

    /** 喷雾设置 - 获取喷雾设置信息 */
    const val CMD_GET_SPRAYSETINFO = 1555
    /** 喷雾设置 - 设置喷雾设置信息 */
    const val CMD_SET_SPRAYSETINFO = 1556
    /** 喷雾设置 - 设置喷雾设置信息响应 */
    const val CMD_SET_SPRAYSETINFO_RE = 1557

    /** 工作时间 - 获取工作时间信息 */
    const val CMD_GET_WORKTIMEINFO = 1558
    /** 工作时间 - 设置工作时间信息 */
    const val CMD_SET_WORKTIMEINFO = 1559
    /** 工作时间 - 设置工作时间信息响应 */
    const val CMD_SET_WORKTIMEINFO_RE = 1560

    /** 喷雾控制 - 设置强制喷雾 */
    const val CMD_SET_FORCESPRAY = 1561
    /** 喷雾控制 - 设置强制喷雾响应 */
    const val CMD_SET_FORCESPRAY_RE = 1562

    /** 喷雾控制 - 设置喷雾模式 */
    const val CMD_SET_SPRAYMDOE = 1563
    /** 喷雾控制 - 设置喷雾模式响应 */
    const val CMD_SET_SPRAYMDOE_RE = 1564

    /** 状态查询 - 获取实时状态 */
    const val CMD_GET_RELTIMESTATUS = 1565
    /** 状态查询 - 获取实时状态响应 */
    const val CMD_GET_RELTIMESTATUS_RE = 1566

    /** 状态查询 - 获取设备实时状态 */
    const val CMD_GET_DEVRELTIMESTATUS = 1567

    /** 子工作时间 - 获取子工作时间信息 */
    const val CMD_GET_SUBWORKTIMEINFO = 1568
    /** 子工作时间 - 设置子工作时间信息 */
    const val CMD_SET_SUBWORKTIMEINFO = 1569
    /** 子工作时间 - 设置子工作时间信息响应 */
    const val CMD_SET_SUBWORKTIMEINFO_RE = 1570

    /** 特殊控制 - 设置展桥循环 */
    const val CMD_SET_ZHANQIAOXUNHUAN = 1571
    /** 特殊控制 - 设置廊桥喷雾模式 */
    const val CMD_SET_LANGQIAOSPRAYMDOE = 1572
    /** 特殊控制 - 设置廊桥定时 */
    const val CMD_SET_LANGQIAODINGSHI = 1573

    /** 数据上报 - 流量计数据 */
    const val CMD_LIULIANGJIDATA = 1574
}