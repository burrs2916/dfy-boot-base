package cn.iocoder.dfy.module.iot.service.device;


import cn.iocoder.dfy.module.iot.controller.admin.device.vo.device.IotDiscoveredBkDeviceVO;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.device.IotProtocolDetectionBkResultVO;
import io.vertx.core.Vertx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * 设备发现扫描等操作的 Service 实现类
 * 负责处理设备的 TCP 扫描、协议检测、设备信息解析等核心业务逻辑
 *
 * @author lwc
 * @date 2025-07-30
 */
@Service
@Validated
public class IotDeviceDiscoveryBkServiceImpl implements IotDeviceDiscoveryBkService {

    private static final Logger logger = LoggerFactory.getLogger(IotDeviceDiscoveryBkServiceImpl.class);

    private static final int DEFAULT_TIMEOUT = 5000; // 5秒超时

//    @Autowired
//    private NetworkUtils networkUtils;
    @Autowired
    private Vertx vertx;

    private String serverId="";
//    @Override
//    public IotProtocolDetectionResultVO detectDeviceProtocol(String host, Integer port) {
//        logger.info("检测设备协议 {}:{}", host, port);
//
//
//
//        try {
//            // 使用NetworkUtils检测协议
//            CompletableFuture<Map<String, Object>> future = networkUtils.detectProtocol(host, port, DEFAULT_TIMEOUT);
//
//            // 等待结果
//            Map<String, Object> result = future.get(DEFAULT_TIMEOUT * 2, TimeUnit.MILLISECONDS);
//
//            // 转换为VO对象
//            return convertToProtocolDetectionResultVO(result);
//
//        } catch (InterruptedException | ExecutionException | TimeoutException e) {
//            logger.error("检测设备协议出错: {}", e.getMessage(), e);
//            return createDefaultProtocolDetectionResult();
//        }
//    }

    @Override
    public List<IotDiscoveredBkDeviceVO> scanDevices(String address, String ipRange, String portRange, Integer timeout) {
        logger.info("在IP范围: {}, 端口范围: {} 扫描TCP设备", ipRange, portRange);

        // 如果未指定超时时间，使用默认值
        if (timeout == null || timeout <= 0) {
            timeout = DEFAULT_TIMEOUT;
        }

        // 手动创建Vertx实例

        // 创建网络工具类实例
//        IotNetworkUtils networkUtils = new IotNetworkUtils(vertx, timeout);


        // 使用 thenAccept 来处理结果
//        future.thenAccept(resultList -> {
//            // 遍历 List<Map<String, Object>>
//            for (Map<String, Object> map : resultList) {
//                // 遍历 Map<String, Object>
//                for (Map.Entry<String, Object> entry : map.entrySet()) {
//                    String key = entry.getKey();
//                    Object value = entry.getValue();
//                    System.out.println("Key: " + key + ", Value: " + value);
//                }
//            }
//        }


        return new ArrayList<>();
    }


    // 转换为DiscoveredDeviceVO对象
    private IotProtocolDetectionBkResultVO convertToProtocolDetectionResultVO(Map<String, Object> deviceInfo) {
        IotProtocolDetectionBkResultVO vo = new IotProtocolDetectionBkResultVO();

        vo.setIp((String) deviceInfo.get("ip"));
        vo.setPort(deviceInfo.get("port") instanceof Integer ?
                (Integer) deviceInfo.get("port") :
                Integer.parseInt(deviceInfo.get("port").toString()));
        vo.setProtocol((String) deviceInfo.get("protocol"));
        vo.setDeviceType((String) deviceInfo.get("deviceType"));
        vo.setStatus((String) deviceInfo.get("status"));
        vo.setMacAddress((String) deviceInfo.get("macAddress"));

        return vo;
    }

    // 创建默认的协议检测结果
    private IotProtocolDetectionBkResultVO createDefaultProtocolDetectionResult() {
        IotProtocolDetectionBkResultVO vo = new IotProtocolDetectionBkResultVO();

        vo.setProtocol("TCP");
        vo.setDeviceType("通用TCP设备");
        vo.setMacAddress(generateRandomMac());
        vo.setSerialNumber("SN" + System.currentTimeMillis());
        vo.setFirmwareVersion("1.0.0");
        vo.setManufacturer("未知厂商");

        return vo;
    }

    // 生成随机MAC地址
    private String generateRandomMac() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int random = (int) (Math.random() * 256);
            sb.append(String.format("%02X", random));
            if (i < 5) sb.append(":");
        }
        return sb.toString();
    }
}
