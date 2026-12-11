package cn.iocoder.dfy.module.iot.utils;

import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetClient;
import io.vertx.core.net.NetClientOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * TCP协议检测器
 */
public class TcpProtocolDetector implements ProtocolDetector {

    private static final Logger logger = LoggerFactory.getLogger(TcpProtocolDetector.class);

    @Override
    public CompletableFuture<Map<String, Object>> detect(Vertx vertx, String host, int port, int timeout) {
        CompletableFuture<Map<String, Object>> result = new CompletableFuture<>();

        NetClientOptions options = new NetClientOptions()
                .setConnectTimeout(timeout)
                .setReconnectAttempts(0);

        NetClient client = vertx.createNetClient(options);

        client.connect(port, host, ar -> {
            if (ar.succeeded()) {
                // 连接成功，至少是一个TCP设备
                Map<String, Object> detectionResult = new HashMap<>();
                detectionResult.put("protocol", "TCP");
                detectionResult.put("deviceType", "通用TCP设备");
                detectionResult.put("macAddress", generateRandomMac());
                detectionResult.put("serialNumber", "SN" + System.currentTimeMillis());
                detectionResult.put("firmwareVersion", "1.0.0");
                detectionResult.put("manufacturer", "未知厂商");
                detectionResult.put("confidence", 0.5); // 基本置信度

                // 尝试获取更多信息
                try {
                    ar.result().write(Buffer.buffer("*IDN?\r\n"), writeAr -> {
                        if (writeAr.succeeded()) {
                            // 设置响应处理器和超时
                            ar.result().handler(buffer -> {
                                String response = buffer.toString().trim();
                                logger.debug("收到响应: {}", response);

                                // 尝试解析响应获取设备信息
                                if (response.contains(",")) {
                                    String[] parts = response.split(",");
                                    if (parts.length >= 2) {
                                        detectionResult.put("manufacturer", parts[0].trim());
                                        detectionResult.put("deviceType", parts[1].trim());
                                        detectionResult.put("confidence", 0.8);
                                    }
                                    if (parts.length >= 3) {
                                        detectionResult.put("serialNumber", parts[2].trim());
                                    }
                                    if (parts.length >= 4) {
                                        detectionResult.put("firmwareVersion", parts[3].trim());
                                    }
                                }

                                ar.result().close();
                                result.complete(detectionResult);
                            });

                            // 设置超时
                            vertx.setTimer(timeout / 2, id -> {
                                if (!result.isDone()) {
                                    ar.result().close();
                                    result.complete(detectionResult);
                                }
                            });
                        } else {
                            ar.result().close();
                            result.complete(detectionResult);
                        }
                    });
                } catch (Exception e) {
                    logger.debug("TCP协议检测过程中出错: {}", e.getMessage());
                    ar.result().close();
                    result.complete(detectionResult);
                }
            } else {
                // 连接失败
                Map<String, Object> detectionResult = new HashMap<>();
                detectionResult.put("protocol", "未知");
                detectionResult.put("confidence", 0.0);
                result.complete(detectionResult);
            }

            // 确保客户端关闭
            client.close();
        });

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
}
