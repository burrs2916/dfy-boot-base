package cn.iocoder.dfy.module.iot.service.device;


import cn.iocoder.dfy.module.iot.controller.admin.device.vo.device.IotDiscoveredBkDeviceVO;

import java.util.List;

/**
 * 设备发现扫描等操作的 Service 接口
 * 负责处理设备的 TCP 扫描、协议检测、设备信息解析等核心业务逻辑
 *
 * @author lwc
 * @date 2025-07-30
 */
public interface IotDeviceDiscoveryBkService {

//    IotProtocolDetectionResultVO detectDeviceProtocol(@NotBlank(message = "设备地址不能为空") String address, @NotNull(message = "设备端口不能为空") @Positive(message = "设备端口必须为正整数") @Max(value = 65535, message = "设备端口不能超过65535") Integer port);


    /**
     * 在指定IP范围和端口范围内扫描设备
     *
     * @param ipRange IP范围，CIDR表示法（例如"192.168.1.0/24"）或单个IP
     * @param portRange 端口范围（例如"8080-8090"）或单个端口
     * @param timeout 连接超时（毫秒）
     * @return 已发现设备列表
     */
    List<IotDiscoveredBkDeviceVO> scanDevices(String address, String ipRange, String portRange, Integer timeout);
}
