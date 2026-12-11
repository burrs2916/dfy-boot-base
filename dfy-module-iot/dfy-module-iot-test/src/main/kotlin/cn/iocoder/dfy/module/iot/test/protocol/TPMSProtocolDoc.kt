package cn.iocoder.dfy.module.iot.test.protocol

/**
 * TPMS协议文档
 *
 * 本文档详细说明了喷雾系统通信协议中各命令码的用途和通信流程。
 *
 * @author lwc
 * @date 2023-07-05
 */
object TPMSProtocolDoc {

    /**
     * 协议概述
     *
     * TPMS (喷雾监控系统) 协议是一种基于TCP/IP的二进制通信协议，用于喷雾设备与控制中心之间的通信。
     * 协议采用命令-响应模式，每个请求都有对应的响应命令码。
     *
     * 协议特点：
     * 1. 二进制格式，高效传输
     * 2. 命令码明确区分不同功能
     * 3. 请求-响应对应关系清晰
     * 4. 支持心跳保活机制
     * 5. 分层设计，便于扩展
     */

    /**
     * 协议基本结构
     *
     * 每个消息包含以下部分：
     * 1. 协议头 (通常包含魔数、版本号等)
     * 2. 命令码 (标识消息类型)
     * 3. 消息体长度
     * 4. 消息体内容
     * 5. 校验和
     *
     * 标准消息格式为63字节，其中：
     * - 0-5字节：协议头
     * - 6-9字节：客户端IP
     * - 10-15字节：客户端MAC
     * - 16-25字节：设备ID
     * - 26-27字节：设备类型
     * - 28-31字节：固件版本
     * - 32-33字节：状态码
     * - 34-58字节：数据负载
     * - 59-62字节：结尾标识/校验和
     */

    /**
     * 命令码分类及通信流程
     */
    object CommandGroups {

        /**
         * 基础命令组
         *
         * 这组命令用于设备基本通信和状态维护
         */
        object BasicCommands {
            /**
             * 获取日期 (290/291)
             *
             * 用途：同步设备时间
             * 流程：
             * 1. 控制中心发送CMD_GET_DATE(290)请求
             * 2. 设备返回CMD_GET_DATE_RE(291)响应，包含当前时间
             */
            const val GET_DATE_DESC = "获取日期命令用于同步设备与服务器的时间"

            /**
             * 版本查询 (292/293/640)
             *
             * 用途：查询设备固件版本
             * 流程：
             * 1. 控制中心发送CMD_VERSION(292)请求
             * 2. 设备返回CMD_VERSION_RE(293)响应，包含版本信息
             * 3. 某些情况下可能有CMD_VERSION_RE_RE(640)二次响应
             */
            const val VERSION_DESC = "版本查询命令用于获取设备当前运行的固件版本"

            /**
             * 心跳机制 (295/294)
             *
             * 用途：保持连接活跃，检测设备在线状态
             * 流程：
             * 1. 设备定期发送CMD_HEARTBEAT(295)心跳包
             * 2. 控制中心返回CMD_HEARTBEAT_RE(294)响应
             *
             * 注意：心跳超时(默认30分钟)将导致连接被认为断开
             */
            const val HEARTBEAT_DESC = "心跳机制用于维持TCP连接并监测设备在线状态"

            /**
             * 软件更新 (53/97)
             *
             * 用途：远程升级设备固件
             * 流程：
             * 1. 控制中心发送CMD_UPDATE_SOFTWARE(53)请求，包含新固件信息
             * 2. 设备返回CMD_UPDATE_RE(97)响应，表示接收更新请求
             * 3. 设备下载并安装新固件
             * 4. 设备重启并应用新固件
             */
            const val UPDATE_DESC = "软件更新命令用于远程升级设备固件"
        }

        /**
         * 配置命令组
         *
         * 这组命令用于设备和系统配置管理
         */
        object ConfigCommands {
            /**
             * 中心配置 (1542-1544)
             *
             * 用途：管理控制中心基础配置
             * 流程：
             * 1. 获取配置：控制中心发送CMD_GET_CENTERBASEINFO(1542)
             * 2. 设置配置：控制中心发送CMD_SET_CENTERBASEINFO(1543)
             * 3. 设备返回CMD_SET_CENTERBASEINFO_RE(1544)确认
             *
             * 配置内容通常包括：
             * - 控制中心ID
             * - 控制中心名称
             * - 网络参数
             * - 基本运行参数
             */
            const val CENTER_CONFIG_DESC = "中心配置命令用于管理控制中心的基础参数设置"

            /**
             * 分区配置 (1545-1549)
             *
             * 用途：管理喷雾系统分区信息
             * 流程：
             * 1. 获取配置：控制中心发送CMD_GET_DISTRACTBASEINFO(1545)
             * 2. 设置配置：控制中心发送CMD_SET_DISTRACTBASEINFO(1546)
             * 3. 设备返回CMD_SET_DISTRACTBASEINFO_RE(1547)确认
             * 4. 删除配置：控制中心发送CMD_DEL_DISTRACTBASEINFO(1548)
             * 5. 设备返回CMD_DEL_DISTRACTBASEINFO_RE(1549)确认
             *
             * 配置内容通常包括：
             * - 分区ID
             * - 分区名称
             * - 分区类型
             * - 关联的传感器和喷头
             */
            const val DISTRICT_CONFIG_DESC = "分区配置命令用于管理喷雾系统的分区划分"

            /**
             * 传感器配置 (1550-1554)
             *
             * 用途：管理系统中的传感器设备
             * 流程：
             * 1. 获取配置：控制中心发送CMD_GET_SENSORBASEINFO(1550)
             * 2. 设置配置：控制中心发送CMD_SET_SENSORBASEINFO(1551)
             * 3. 设备返回CMD_SET_SENSORBASEINFO_RE(1552)确认
             * 4. 删除配置：控制中心发送CMD_DEL_SENSORBASEINFO(1553)
             * 5. 设备返回CMD_DEL_SENSORBASEINFO_RE(1554)确认
             *
             * 配置内容通常包括：
             * - 传感器ID
             * - 传感器类型(温度、湿度、PM2.5等)
             * - 阈值设置
             * - 采样频率
             * - 报警设置
             */
            const val SENSOR_CONFIG_DESC = "传感器配置命令用于管理系统中各类传感器的参数"

            /**
             * 喷雾设置 (1555-1557)
             *
             * 用途：配置喷雾系统工作参数
             * 流程：
             * 1. 获取配置：控制中心发送CMD_GET_SPRAYSETINFO(1555)
             * 2. 设置配置：控制中心发送CMD_SET_SPRAYSETINFO(1556)
             * 3. 设备返回CMD_SET_SPRAYSETINFO_RE(1557)确认
             *
             * 配置内容通常包括：
             * - 喷雾强度
             * - 喷雾模式
             * - 喷雾持续时间
             * - 喷雾间隔
             */
            const val SPRAY_CONFIG_DESC = "喷雾设置命令用于配置喷雾系统的工作参数"
        }

        /**
         * 控制命令组
         *
         * 这组命令用于实时控制设备行为
         */
        object ControlCommands {
            /**
             * 工作时间设置 (1558-1560)
             *
             * 用途：配置设备自动工作的时间段
             * 流程：
             * 1. 获取配置：控制中心发送CMD_GET_WORKTIMEINFO(1558)
             * 2. 设置配置：控制中心发送CMD_SET_WORKTIMEINFO(1559)
             * 3. 设备返回CMD_SET_WORKTIMEINFO_RE(1560)确认
             *
             * 配置内容通常包括：
             * - 开始时间
             * - 结束时间
             * - 重复模式(每天、工作日、周末等)
             * - 是否启用
             */
            const val WORKTIME_DESC = "工作时间设置命令用于配置设备的自动运行时间表"

            /**
             * 强制喷雾控制 (1561-1562)
             *
             * 用途：手动触发喷雾操作
             * 流程：
             * 1. 控制中心发送CMD_SET_FORCESPRAY(1561)请求
             * 2. 设备返回CMD_SET_FORCESPRAY_RE(1562)确认
             * 3. 设备执行喷雾操作
             *
             * 控制参数通常包括：
             * - 喷雾区域
             * - 喷雾持续时间
             * - 喷雾强度
             */
            const val FORCE_SPRAY_DESC = "强制喷雾控制命令用于手动触发喷雾操作"

            /**
             * 喷雾模式设置 (1563-1564)
             *
             * 用途：切换不同的喷雾工作模式
             * 流程：
             * 1. 控制中心发送CMD_SET_SPRAYMDOE(1563)请求
             * 2. 设备返回CMD_SET_SPRAYMDOE_RE(1564)确认
             *
             * 模式类型通常包括：
             * - 自动模式(根据传感器数据)
             * - 定时模式(按时间表)
             * - 手动模式(人工控制)
             * - 智能模式(根据算法优化)
             */
            const val SPRAY_MODE_DESC = "喷雾模式设置命令用于切换不同的工作模式"

            /**
             * 子工作时间设置 (1568-1570)
             *
             * 用途：配置更细粒度的工作时间段
             * 流程：
             * 1. 获取配置：控制中心发送CMD_GET_SUBWORKTIMEINFO(1568)
             * 2. 设置配置：控制中心发送CMD_SET_SUBWORKTIMEINFO(1569)
             * 3. 设备返回CMD_SET_SUBWORKTIMEINFO_RE(1570)确认
             */
            const val SUB_WORKTIME_DESC = "子工作时间设置命令用于配置更精细的工作时间安排"
        }

        /**
         * 状态查询命令组
         *
         * 这组命令用于查询设备和系统状态
         */
        object StatusCommands {
            /**
             * 获取所有信息 (1541)
             *
             * 用途：一次性获取设备所有配置和状态信息
             * 流程：
             * 1. 控制中心发送CMD_GET_ALL_INFO(1541)请求
             * 2. 设备返回包含所有信息的响应
             */
            const val ALL_INFO_DESC = "获取所有信息命令用于一次性获取设备的完整状态"

            /**
             * 获取实时状态 (1565-1566)
             *
             * 用途：查询系统当前运行状态
             * 流程：
             * 1. 控制中心发送CMD_GET_RELTIMESTATUS(1565)请求
             * 2. 设备返回CMD_GET_RELTIMESTATUS_RE(1566)响应
             *
             * 状态信息通常包括：
             * - 当前工作模式
             * - 传感器实时数据
             * - 喷雾状态
             * - 报警信息
             */
            const val REALTIME_STATUS_DESC = "获取实时状态命令用于查询系统当前运行状态"

            /**
             * 获取设备实时状态 (1567)
             *
             * 用途：查询特定设备的详细状态
             * 流程：
             * 1. 控制中心发送CMD_GET_DEVRELTIMESTATUS(1567)请求
             * 2. 设备返回详细状态信息
             */
            const val DEVICE_STATUS_DESC = "获取设备实时状态命令用于查询特定设备的详细状态"
        }

        /**
         * 特殊功能命令组
         *
         * 这组命令用于特定场景的专用功能
         */
        object SpecialCommands {
            /**
             * 展桥循环设置 (1571)
             *
             * 用途：配置展桥区域的循环喷雾模式
             * 流程：
             * 1. 控制中心发送CMD_SET_ZHANQIAOXUNHUAN(1571)请求
             * 2. 设备执行相应配置
             */
            const val ZHANQIAO_DESC = "展桥循环设置命令用于配置展桥区域的特殊喷雾模式"

            /**
             * 廊桥喷雾模式 (1572)
             *
             * 用途：配置廊桥区域的喷雾模式
             * 流程：
             * 1. 控制中心发送CMD_SET_LANGQIAOSPRAYMDOE(1572)请求
             * 2. 设备执行相应配置
             */
            const val LANGQIAO_MODE_DESC = "廊桥喷雾模式命令用于配置廊桥区域的特殊喷雾模式"

            /**
             * 廊桥定时设置 (1573)
             *
             * 用途：配置廊桥区域的定时喷雾
             * 流程：
             * 1. 控制中心发送CMD_SET_LANGQIAODINGSHI(1573)请求
             * 2. 设备执行相应配置
             */
            const val LANGQIAO_TIMER_DESC = "廊桥定时设置命令用于配置廊桥区域的定时喷雾"

            /**
             * 流量计数据上报 (1574)
             *
             * 用途：上报流量计测量数据
             * 流程：
             * 1. 设备发送CMD_LIULIANGJIDATA(1574)数据
             * 2. 控制中心处理并存储数据
             */
            const val FLOW_METER_DESC = "流量计数据上报命令用于传输流量监测数据"
        }
    }

    /**
     * 典型通信流程示例
     */
    object CommunicationFlows {
        /**
         * 设备初始连接流程
         *
         * 1. 设备连接到服务器TCP端口
         * 2. 设备发送心跳包(CMD_HEARTBEAT)
         * 3. 服务器响应心跳(CMD_HEARTBEAT_RE)
         * 4. 服务器查询设备版本(CMD_VERSION)
         * 5. 设备返回版本信息(CMD_VERSION_RE)
         * 6. 服务器同步时间(CMD_GET_DATE)
         * 7. 设备确认时间同步(CMD_GET_DATE_RE)
         * 8. 服务器获取设备所有信息(CMD_GET_ALL_INFO)
         */
        const val DEVICE_CONNECTION = "设备初始连接流程"

        /**
         * 配置更新流程
         *
         * 1. 服务器发送获取当前配置请求(如CMD_GET_SPRAYSETINFO)
         * 2. 设备返回当前配置
         * 3. 服务器发送新配置(如CMD_SET_SPRAYSETINFO)
         * 4. 设备应用新配置并确认(如CMD_SET_SPRAYSETINFO_RE)
         */
        const val CONFIG_UPDATE = "配置更新流程"

        /**
         * 状态监控流程
         *
         * 1. 服务器定期发送状态查询(CMD_GET_RELTIMESTATUS)
         * 2. 设备返回当前状态(CMD_GET_RELTIMESTATUS_RE)
         * 3. 如有异常，服务器可能发送控制命令调整
         */
        const val STATUS_MONITORING = "状态监控流程"

        /**
         * 固件升级流程
         *
         * 1. 服务器发送升级请求(CMD_UPDATE_SOFTWARE)
         * 2. 设备确认接收请求(CMD_UPDATE_RE)
         * 3. 设备下载新固件
         * 4. 设备安装新固件并重启
         * 5. 设备重新连接并报告新版本
         */
        const val FIRMWARE_UPDATE = "固件升级流程"
    }
}