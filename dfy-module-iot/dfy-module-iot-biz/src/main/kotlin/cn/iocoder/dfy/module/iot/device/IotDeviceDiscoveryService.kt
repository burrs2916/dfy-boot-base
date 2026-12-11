package cn.iocoder.dfy.module.iot.service.device

import cn.iocoder.dfy.module.iot.api.device.vo.IotDiscoveredDeviceVO
import kotlinx.coroutines.flow.Flow

/**
 * 设备发现扫描等操作的 Service 接口
 * 负责处理设备的 TCP 扫描、协议检测、设备信息解析等核心业务逻辑
 *
 * @author lwc
 * @date 2025-07-30
 */
interface IotDeviceDiscoveryService {

    /**
     * 被动扫描设备
     *
     * @param port 监听端口
     * @param host 监听主机地址，默认为"0.0.0.0"（所有网卡）
     * @return 发现的设备流
     */
    suspend fun passiveScanDevices(portRange:String ,protocol: String, timeout: Int? = null): Flow<IotDiscoveredDeviceVO>
}
