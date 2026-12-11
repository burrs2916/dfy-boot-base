package cn.iocoder.dfy.module.iot.utils;


import io.vertx.core.Vertx;

import java.util.Map;
import java.util.concurrent.CompletableFuture;


/**
 * 协议检测器接口
 */
public interface ProtocolDetector {

    CompletableFuture<Map<String, Object>> detect(Vertx vertx, String host, int port, int timeout);
}
