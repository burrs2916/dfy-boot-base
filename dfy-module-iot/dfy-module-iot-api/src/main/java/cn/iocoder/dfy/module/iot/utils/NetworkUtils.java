package cn.iocoder.dfy.module.iot.utils;

import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetClient;
import io.vertx.core.net.NetClientOptions;
import io.vertx.core.net.NetSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 网络工具类，用于设备发现、协议检测等功能
 */
@Component
public class NetworkUtils {

    private static final Logger logger = LoggerFactory.getLogger(NetworkUtils.class);

    private Vertx vertx;

    private final Map<String, ProtocolDetector> protocolDetectors = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        vertx = Vertx.vertx();

        // 注册协议检测器
        registerProtocolDetectors();

        logger.info("NetworkUtils 初始化完成");
    }

    @PreDestroy
    public void destroy() {
        if (vertx != null) {
            vertx.close();
        }
        logger.info("NetworkUtils 已销毁");
    }

    /**
     * 测试与远程主机的连接
     *
     * @param host 主机地址
     * @param port 端口号
     * @param timeout 超时时间（毫秒）
     * @return 连接结果的CompletableFuture
     */
    public CompletableFuture<Boolean> testConnection(String host, int port, int timeout) {
        CompletableFuture<Boolean> result = new CompletableFuture<>();

        NetClientOptions options = new NetClientOptions()
                .setConnectTimeout(timeout)
                .setReconnectAttempts(0);

        NetClient client = vertx.createNetClient(options);

        client.connect(port, host, ar -> {
            if (ar.succeeded()) {
                NetSocket socket = ar.result();
                socket.close();
                result.complete(true);
            } else {
                logger.debug("连接测试失败: {}", ar.cause().getMessage());
                result.complete(false);
            }
            client.close();
        });

        return result;
    }

    /**
     * 检测设备协议
     *
     * @param host 主机地址
     * @param port 端口号
     * @param timeout 超时时间（毫秒）
     * @return 检测结果的CompletableFuture
     */
    public CompletableFuture<Map<String, Object>> detectProtocol(String host, int port, int timeout) {
        CompletableFuture<Map<String, Object>> result = new CompletableFuture<>();

        // 首先测试主机是否可达
        testConnection(host, port, timeout).thenAccept(connected -> {
            if (!connected) {
                result.complete(createDefaultDetectionResult());
                return;
            }

            // 尝试检测协议
            detectProtocolInternal(host, port, timeout).thenAccept(result::complete);
        });

        return result;
    }

    /**
     * 扫描网络中的设备
     *
     * @param ipRange IP范围
     * @param portRange 端口范围
     * @param timeout 超时时间（毫秒）
     * @return 扫描结果的CompletableFuture
     */
    public CompletableFuture<List<Map<String, Object>>> scanNetwork(String ipRange, String portRange, int timeout) {
        CompletableFuture<List<Map<String, Object>>> result = new CompletableFuture<>();
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            // 解析IP范围
            List<String> ips = parseIpRange(ipRange);
            // 解析端口范围
            List<Integer> ports = parsePortRange(portRange);

            if (ips.isEmpty() || ports.isEmpty()) {
                result.complete(results);
                return result;
            }

            // 创建所有扫描任务的Future列表
            List<CompletableFuture<Map<String, Object>>> futures = new ArrayList<>();

            // 扫描每个IP和端口组合
            for (String ip : ips) {
                for (Integer port : ports) {
                    CompletableFuture<Map<String, Object>> future = scanSingleTarget(ip, port, timeout);
                    futures.add(future);
                }
            }

            // 等待所有扫描完成或超时
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .thenRun(() -> {
                        try {
                            Thread.sleep(timeout * 2);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Timeout after " + timeout * 2 + " ms", e);
                        }
                    })
                    .handle((v, ex) -> {
                        // 处理已完成的Future
                        for (CompletableFuture<Map<String, Object>> future : futures) {
                            if (future.isDone() && !future.isCompletedExceptionally()) {
                                try {
                                    Map<String, Object> deviceInfo = future.get();
                                    if (deviceInfo != null && "online".equals(deviceInfo.get("status"))) {
                                        results.add(deviceInfo);
                                    }
                                } catch (Exception e) {
                                    logger.debug("获取扫描结果出错: {}", e.getMessage());
                                }
                            }
                        }
                        result.complete(results);
                        return null;
                    });

        } catch (Exception e) {
            logger.error("扫描网络出错: {}", e.getMessage(), e);
            result.complete(results);
        }

        return result;
    }

    private CompletableFuture<Map<String, Object>> scanSingleTarget(String ip, int port, int timeout) {
        CompletableFuture<Map<String, Object>> result = new CompletableFuture<>();

        NetClientOptions options = new NetClientOptions()
                .setConnectTimeout(timeout)
                .setReconnectAttempts(0);

        NetClient client = vertx.createNetClient(options);
        Map<String, Object> deviceInfo = new HashMap<>();
        client.connect(port, ip, ar -> {
            deviceInfo.put("ip", ip);
            deviceInfo.put("port", port);

            if (ar.succeeded()) {
                NetSocket socket = ar.result();
                deviceInfo.put("status", "online");
                deviceInfo.put("protocol", "TCP");

                // 绑定连接关闭事件
                socket.closeHandler(v -> {
                    if (!result.isDone()) {
                        // 若关闭时还未完成，补充默认信息
                        deviceInfo.putIfAbsent("deviceType", "未知设备");
                        result.complete(deviceInfo);
                    }
                });

                // 检测设备类型（带超时）
                detectDeviceType(socket, timeout)
                        .thenAccept(typeInfo -> {
                            deviceInfo.putAll(typeInfo);
                            socket.close();
                            client.close();
                            result.complete(deviceInfo);
                        })
                        .exceptionally(e -> { // 捕获detect过程中的异常
                            deviceInfo.put("error", e.getMessage());
                            socket.close();
                            client.close();
                            result.complete(deviceInfo);
                            return null;
                        });
            } else {
                // 连接失败：记录原因
                deviceInfo.put("status", "offline");
                deviceInfo.put("reason", ar.cause().getMessage());
                client.close();
                result.complete(deviceInfo);
            }
        });

        // 为整个扫描添加全局超时（防止NetClient自身异常导致未完成）
        vertx.setTimer(timeout + 1000, id -> {
            if (!result.isDone()) {
                deviceInfo.put("status", "timeout");
                result.complete(deviceInfo);
            }
        });

        return result;
    }

    private CompletableFuture<Map<String, Object>> detectProtocolInternal(String host, int port, int timeout) {
        CompletableFuture<Map<String, Object>> result = new CompletableFuture<>();

        // 创建一个Map来存储每个检测器的检测结果
        Map<String, CompletableFuture<Map<String, Object>>> detectionResults = new HashMap<>();

        // 运行所有协议检测器
        for (Map.Entry<String, ProtocolDetector> entry : protocolDetectors.entrySet()) {
            String protocolName = entry.getKey();
            ProtocolDetector detector = entry.getValue();

            detectionResults.put(protocolName, detector.detect(vertx, host, port, timeout));
        }

        // 等待所有检测器完成或超时
        CompletableFuture.allOf(detectionResults.values().toArray(new CompletableFuture[0]))
                .thenApply(f -> {
                    return f;
                })
                .handle((v, ex) -> {
                    // 找到最有可能的协议
                    Map<String, Object> bestMatch = findBestProtocolMatch(detectionResults);

                    if (bestMatch.isEmpty()) {
                        // 没有检测到协议，返回默认值
                        result.complete(createDefaultDetectionResult());
                    } else {
                        result.complete(bestMatch);
                    }
                    return null;
                });

        return result;
    }

    private Map<String, Object> findBestProtocolMatch(Map<String, CompletableFuture<Map<String, Object>>> detectionResults) {
        Map<String, Object> bestMatch = new HashMap<>();
        double highestConfidence = 0.0;

        for (Map.Entry<String, CompletableFuture<Map<String, Object>>> entry : detectionResults.entrySet()) {
            try {
                // 获取已完成的结果
                if (entry.getValue().isDone() && !entry.getValue().isCompletedExceptionally()) {
                    Map<String, Object> result = entry.getValue().get();
                    double confidence = result.containsKey("confidence") ?
                            (double) result.get("confidence") : 0.0;

                    if (confidence > highestConfidence) {
                        highestConfidence = confidence;
                        bestMatch = result;
                    }
                }
            } catch (Exception e) {
                logger.debug("获取{}协议检测结果出错: {}",
                        entry.getKey(), e.getMessage());
            }
        }

        return bestMatch;
    }

    private CompletableFuture<Map<String, Object>> detectDeviceType(NetSocket socket, int timeout) {
        CompletableFuture<Map<String, Object>> typeFuture = new CompletableFuture<>();
        Map<String, Object> typeInfo = new HashMap<>();
        // 默认值（若识别失败）
        typeInfo.put("deviceType", "未知设备");
        typeInfo.put("manufacturer", "未知厂商");

        // 1. 设置超时机制
        vertx.setTimer(timeout, id -> {
            if (!typeFuture.isDone()) {
                typeFuture.complete(typeInfo); // 超时后返回默认值
            }
        });

        // 2. 读取设备数据（处理粘包：累计数据直到超时或足够识别）
        StringBuilder dataBuffer = new StringBuilder();
        socket.handler(buffer -> {
            // 累加数据（支持多编码尝试）
            String utf8Data = buffer.toString(StandardCharsets.UTF_8);
            String gbkData;
            try {
                gbkData = buffer.toString("GBK");
            } catch (Exception e) {
                gbkData = "";
            }
            dataBuffer.append(utf8Data).append(gbkData);
        });

        // 3. 发送识别命令（主动触发设备响应）
        socket.write(Buffer.buffer("version\r\n", String.valueOf(StandardCharsets.ISO_8859_1))); // 适配工业设备编码
        socket.write(Buffer.buffer("show device\r\n", String.valueOf(StandardCharsets.ISO_8859_1)));

        // 4. 延迟识别（等待设备完整响应，时间短于超时）
        vertx.setTimer(1000, id -> { // 1秒后解析数据（可根据设备调整）
            if (!typeFuture.isDone()) {
                String allData = dataBuffer.toString();
                // 匹配厂商特征
                if (allData.contains("Huawei") || allData.contains("华为")) {
                    typeInfo.put("manufacturer", "华为");
                } else if (allData.contains("Cisco") || allData.contains("思科")) {
                    typeInfo.put("manufacturer", "思科");
                } else if (allData.contains("MineSwitch") || allData.contains("矿用交换机")) {
                    typeInfo.put("manufacturer", "矿用设备厂商");
                }

                // 匹配设备类型
                if (allData.contains("Switch") || allData.contains("交换机")) {
                    typeInfo.put("deviceType", "网络交换机");
                } else if (allData.contains("Gateway") || allData.contains("网关")) {
                    typeInfo.put("deviceType", "网关设备");
                }

                typeFuture.complete(typeInfo);
            }
        });

        // 5. 处理连接异常
        socket.exceptionHandler(e -> {
            if (!typeFuture.isDone()) {
                typeFuture.complete(typeInfo); // 异常时返回默认值
            }
        });

        return typeFuture;
    }

    private Map<String, Object> createDefaultDetectionResult() {
        Map<String, Object> result = new HashMap<>();
        result.put("protocol", "TCP");
        result.put("deviceType", "通用TCP设备");
        result.put("macAddress", generateRandomMac());
        result.put("serialNumber", "SN" + System.currentTimeMillis());
        result.put("firmwareVersion", "1.0.0");
        result.put("manufacturer", "未知厂商");
        result.put("confidence", 0.1);
        return result;
    }

    private String generateRandomMac() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int random = (int) (Math.random() * 256);
            sb.append(String.format("%02X", random));
            if (i < 5) sb.append(":");
        }
        return sb.toString();
    }

    // 解析IP范围
    public List<String> parseIpRange(String ipRange) {
        List<String> ips = new ArrayList<>();

        try {
            if (ipRange.contains("/")) {
                // CIDR格式
                String[] parts = ipRange.split("/");
                String baseIp = parts[0];
                int prefix = Integer.parseInt(parts[1]);

                // 简单实现，仅支持/24及以上
                if (prefix >= 24) {
                    String[] octets = baseIp.split("\\.");
                    String networkPrefix = octets[0] + "." + octets[1] + "." + octets[2] + ".";

                    int hosts = (int) Math.pow(2, 32 - prefix);
                    int start = 0;
                    if (prefix == 24) start = 1;

                    for (int i = start; i < hosts && i < 255; i++) {
                        ips.add(networkPrefix + i);
                    }
                }
            } else if (ipRange.contains("-")) {
                // 范围格式
                String[] endpoints = ipRange.split("-");
                String startIp = endpoints[0].trim();
                String endIp = endpoints[1].trim();

                // 简单实现，仅支持同一网段
                String[] startOctets = startIp.split("\\.");
                String[] endOctets = endIp.split("\\.");

                if (startOctets.length == 4 && endOctets.length == 4 &&
                        startOctets[0].equals(endOctets[0]) &&
                        startOctets[1].equals(endOctets[1]) &&
                        startOctets[2].equals(endOctets[2])) {

                    String networkPrefix = startOctets[0] + "." + startOctets[1] + "." + startOctets[2] + ".";
                    int startHost = Integer.parseInt(startOctets[3]);
                    int endHost = Integer.parseInt(endOctets[3]);

                    for (int i = startHost; i <= endHost && i < 255; i++) {
                        ips.add(networkPrefix + i);
                    }
                }
            } else {
                // 单个IP
                ips.add(ipRange);
            }
        } catch (Exception e) {
            logger.error("解析IP范围出错: {}", e.getMessage(), e);
        }

        return ips;
    }

    // 解析端口范围
    public List<Integer> parsePortRange(String portRange) {
        List<Integer> ports = new ArrayList<>();

        try {
            if (portRange.contains("-")) {
                // 范围格式
                String[] endpoints = portRange.split("-");
                int startPort = Integer.parseInt(endpoints[0].trim());
                int endPort = Integer.parseInt(endpoints[1].trim());

                for (int i = startPort; i <= endPort && i <= 65535; i++) {
                    ports.add(i);
                }
            } else if (portRange.contains(",")) {
                // 逗号分隔格式
                String[] portStrings = portRange.split(",");
                for (String portString : portStrings) {
                    int port = Integer.parseInt(portString.trim());
                    if (port > 0 && port <= 65535) {
                        ports.add(port);
                    }
                }
            } else {
                // 单个端口
                int port = Integer.parseInt(portRange.trim());
                if (port > 0 && port <= 65535) {
                    ports.add(port);
                }
            }
        } catch (Exception e) {
            logger.error("解析端口范围出错: {}", e.getMessage(), e);
        }

        return ports;
    }

    private void registerProtocolDetectors() {
        // 注册TCP检测器
        protocolDetectors.put("TCP", new TcpProtocolDetector());

//        // 注册MQTT检测器
//        protocolDetectors.put("MQTT", new MqttProtocolDetector());
//
//        // 注册HTTP检测器
//        protocolDetectors.put("HTTP", new HttpProtocolDetector());
//
//        // 注册Modbus检测器
//        protocolDetectors.put("MODBUS", new ModbusProtocolDetector());
    }


}
