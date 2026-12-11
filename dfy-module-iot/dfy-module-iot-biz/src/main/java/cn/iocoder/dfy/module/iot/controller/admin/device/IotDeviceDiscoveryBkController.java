package cn.iocoder.dfy.module.iot.controller.admin.device;


import cn.iocoder.dfy.framework.common.pojo.CommonResult;
import cn.iocoder.dfy.module.iot.controller.admin.device.dto.IotScanBkRequest;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.device.IotDiscoveredBkDeviceVO;
import cn.iocoder.dfy.module.iot.service.device.IotDeviceDiscoveryBkService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

import java.util.List;

import static cn.iocoder.dfy.framework.common.pojo.CommonResult.success;


/**
 * 设备发现控制器
 * 处理设备发现和协议检测请求
 */
//@Tag(name = "管理后台 - IoT设备")
//@RestController
//@RequestMapping("/iot/device/discovery")
//@Validated
public class IotDeviceDiscoveryBkController {

    @Resource
    private IotDeviceDiscoveryBkService deviceDiscoveryService;

    /**
     * 检测设备协议
     *
     * @param request 协议检测参数，包含设备IP地址和端口信息
     * @return 协议检测结果，包含设备支持的协议类型、设备型号等信息
     * @author lwc
     * @date 2025-07-30
     */
//    @PostMapping("/detect-protocol")
//    @Operation(summary = "检测设备协议", description = "通过设备IP地址和端口，探测设备支持的通信协议及基础设备信息")
//    public CommonResult<IotProtocolDetectionResultVO> detectDeviceProtocol(@RequestBody @Valid IotProtocolDetectRequest request) {
//        IotProtocolDetectionResultVO res=deviceDiscoveryService.detectDeviceProtocol(
//                request.getAddress(),
//                request.getPort());
//        return success(res);
//    }


    /**
     * 主动扫描网络设备
     *
     * @param request 扫描参数
     * @return 发现的设备列表
     */
//    @PostMapping("/scan")
//    public CommonResult<List<IotDiscoveredDeviceVO>> scanTcpDevices(@RequestBody IotScanRequest request) {
//        return success(deviceDiscoveryService.scanDevices(
//                request.getIpRange(),
//                request.getPortRange(),
//                request.getTimeout()));
//    }


    /**
     * 主动扫描网络设备
     *
     * @param request 扫描参数
     * @return 发现的设备列表
     */
    @PostMapping("/passive-scan")
    public CommonResult<List<IotDiscoveredBkDeviceVO>> passiveScanDevices(@RequestBody IotScanBkRequest request) {
        return success(deviceDiscoveryService.scanDevices(
                request.getAddress(),
                request.getIpRange(),
                request.getPortRange(),
                request.getTimeout()));
    }



}
