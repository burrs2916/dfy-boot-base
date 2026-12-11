package cn.iocoder.dfy.module.iot.edge

import com.fasterxml.jackson.databind.ObjectMapper
import io.vertx.core.Vertx
import io.vertx.mqtt.MqttClient
import io.vertx.mqtt.MqttClientOptions
import io.vertx.mqtt.messages.MqttPublishMessage
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import javax.annotation.PostConstruct
import javax.annotation.PreDestroy
import cn.iocoder.dfy.module.iot.service.edgenode.EdgeNodeService
import cn.iocoder.dfy.module.iot.service.protocolinstance.ProtocolInstanceService
import cn.iocoder.dfy.module.iot.service.device.IotDeviceService
import cn.iocoder.dfy.module.iot.service.message.IotDeviceMessageService
import cn.iocoder.dfy.module.iot.service.product.IotProductService
import cn.iocoder.dfy.module.iot.mq.message.IotDeviceMessage
import cn.iocoder.dfy.module.iot.enums.device.IotDeviceMessageTypeEnum
import cn.iocoder.dfy.module.iot.enums.device.IotDeviceMessageIdentifierEnum
import cn.iocoder.dfy.module.iot.dal.mysql.device.IotDeviceMapper
import cn.iocoder.dfy.framework.tenant.core.util.TenantUtils
import java.time.LocalDateTime
import java.time.Instant
import java.time.ZoneId

@Component
class CloudMqttSubscriber(
    private val vertx: Vertx,
    private val edgeNodeService: EdgeNodeService,
    private val protocolInstanceService: ProtocolInstanceService,
    private val deviceService: IotDeviceService,
    private val messageService: IotDeviceMessageService,
    private val productService: IotProductService,
    private val deviceMapper: IotDeviceMapper
) {

    private val logger = LoggerFactory.getLogger(CloudMqttSubscriber::class.java)
    private val objectMapper = ObjectMapper()

    /** 安全获取字符串：JSON null / 缺失 → Kotlin null，避免 NullNode.asText() 返回 "null" */
    private fun com.fasterxml.jackson.databind.JsonNode?.safeText(): String? =
        this?.takeIf { !it.isNull }?.asText()

    /** 安全获取整数：JSON null / 缺失 → Kotlin null，避免 NullNode.asInt() 返回 0 */
    private fun com.fasterxml.jackson.databind.JsonNode?.safeInt(): Int? =
        this?.takeIf { !it.isNull }?.asInt()

    @Value("\${iot.verneMq.username:cloud}")
    private lateinit var username: String

    @Value("\${iot.verneMq.password:key@00}")
    private lateinit var password: String

    @Value("\${iot.verneMq.hostUrl:tcp://127.0.0.1:18830}")
    private lateinit var hostUrl: String

    @Value("\${iot.verneMq.client-id:cloud-subscriber}")
    private lateinit var clientId: String

    @Value("\${iot.verneMq.keepalive:60}")
    private var keepAlive: Int = 60

    @Value("\${iot.verneMq.clearSession:true}")
    private var clearSession: Boolean = true

    private var mqttClient: MqttClient? = null

    @PostConstruct
    fun init() {
        connectAndSubscribe()
    }

    private fun connectAndSubscribe() {
        val parsed = parseHostUrl(hostUrl) ?: run {
            logger.error("无法解析MQTT hostUrl: $hostUrl")
            return
        }
        val (host, port) = parsed

        val options = MqttClientOptions()
            .setClientId(clientId)
            .setUsername(username)
            .setPassword(password)
            .setCleanSession(clearSession)
            .setKeepAliveInterval(keepAlive)

        mqttClient = MqttClient.create(vertx, options)

        mqttClient?.publishHandler { message ->
            handleMessage(message)
        }

        mqttClient?.closeHandler {
            logger.warn("MQTT连接已关闭，尝试重新连接...")
            vertx.setTimer(1000) {
                connectAndSubscribe()
            }
        }

        mqttClient?.connect(port, host) { ar ->
            if (ar.succeeded()) {
                logger.info("云端MQTT客户端连接成功")

                mqttClient?.subscribe("edge/+/lifecycle/online", 1) { subAr ->
                    if (subAr.succeeded()) {
                        logger.info("订阅主题 edge/+/lifecycle/online 成功")
                    } else {
                        logger.error("订阅主题失败: ${subAr.cause().message}")
                    }
                }

                mqttClient?.subscribe("edge/+/+/lifecycle/state", 1) { subAr ->
                    if (subAr.succeeded()) {
                        logger.info("订阅主题 edge/+/+/lifecycle/state 成功")
                    } else {
                        logger.error("订阅主题失败: ${subAr.cause().message}")
                    }
                }

                mqttClient?.subscribe("edge/+/device/online", 1) { subAr ->
                    if (subAr.succeeded()) {
                        logger.info("订阅主题 edge/+/device/online 成功")
                    } else {
                        logger.error("订阅主题失败: ${subAr.cause().message}")
                    }
                }

                mqttClient?.subscribe("edge/+/device/offline", 1) { subAr ->
                    if (subAr.succeeded()) {
                        logger.info("订阅主题 edge/+/device/offline 成功")
                    } else {
                        logger.error("订阅主题失败: ${subAr.cause().message}")
                    }
                }

                mqttClient?.subscribe("edge/+/device/sync", 1) { subAr ->
                    if (subAr.succeeded()) {
                        logger.info("订阅主题 edge/+/device/sync 成功")
                    } else {
                        logger.error("订阅主题失败: ${subAr.cause().message}")
                    }
                }

                mqttClient?.subscribe("edge/+/device/property/report", 1) { subAr ->
                    if (subAr.succeeded()) {
                        logger.info("订阅主题 edge/+/device/property/report 成功")
                    } else {
                        logger.error("订阅主题失败: ${subAr.cause().message}")
                    }
                }

                mqttClient?.subscribe("edge/+/device/event/report", 1) { subAr ->
                    if (subAr.succeeded()) {
                        logger.info("订阅主题 edge/+/device/event/report 成功")
                    } else {
                        logger.error("订阅主题失败: ${subAr.cause().message}")
                    }
                }
            } else {
                logger.error("MQTT连接失败: ${ar.cause().message}")
                vertx.setTimer(1000) {
                    connectAndSubscribe()
                }
            }
        }
    }

    private fun parseHostUrl(url: String): Pair<String, Int>? {
        return try {
            val withoutProtocol = url.removePrefix("tcp://").removePrefix("mqtt://").removePrefix("ssl://")
            val parts = withoutProtocol.split(":")
            val host = parts.getOrNull(0) ?: return null
            val port = parts.getOrNull(1)?.toIntOrNull() ?: return null
            Pair(host, port)
        } catch (e: Exception) {
            logger.error("解析hostUrl失败: $url", e)
            null
        }
    }

    private fun handleMessage(message: MqttPublishMessage) {
        val topic = message.topicName()
        val payload = message.payload().toString()

        logger.info("收到MQTT消息 - Topic: $topic, Payload: $payload")

        when {
            topic.contains("/lifecycle/online") -> handleOnlineMessage(payload)
            topic.contains("/lifecycle/state") -> handleProtocolInstanceLifecycleMessage(payload)
            topic.contains("/device/online") -> handleDeviceOnlineMessage(payload)
            topic.contains("/device/offline") -> handleDeviceOfflineMessage(payload)
            topic.contains("/device/sync") -> handleDeviceSyncMessage(payload)
            topic.contains("/device/property/report") -> handleDeviceReportMessage(payload, IotDeviceMessageTypeEnum.PROPERTY.type, IotDeviceMessageIdentifierEnum.PROPERTY_REPORT.identifier)
            topic.contains("/device/event/report") -> handleDeviceReportMessage(payload, IotDeviceMessageTypeEnum.EVENT.type, "report")
        }
    }

    private fun handleOnlineMessage(payload: String) {
        try {
            val json = objectMapper.readTree(payload)
            val nodeId = json["node_id"]?.asText()
            val tenantId = json["tenant_id"]?.asText()
            val userId = json["user_id"]?.asText()
            val online = json["online"]?.asBoolean() ?: false
            val timestampStr = json["timestamp"]?.asText()
            val timestamp = timestampStr?.toLongOrNull() ?: (System.currentTimeMillis() / 1000)

            if (nodeId.isNullOrBlank()) {
                logger.warn("节点状态消息中 nodeId 为空")
                return
            }

            if (tenantId.isNullOrBlank()) {
                logger.warn("节点状态消息中 tenantId 为空")
                return
            }

            TenantUtils.execute(tenantId.toLong()) {
                edgeNodeService.updateOrCreateNodeStatus(nodeId, online, timestamp, userId)
                
                if (!online) {
                    val updatedProtocolCount = protocolInstanceService.updateProtocolInstanceStateByNodeId(nodeId, "STOPPED")
                    logger.info("节点离线，批量更新协议实例状态 - nodeId: $nodeId, 更新数量: $updatedProtocolCount")
                    
                    val updatedDeviceCount = deviceService.updateDevicesOfflineByNodeId(nodeId)
                    logger.info("节点离线，批量更新设备状态为离线 - nodeId: $nodeId, 更新数量: $updatedDeviceCount")
                }
            }
            logger.info("节点状态更新成功 - nodeId: $nodeId, tenantId: $tenantId, userId: $userId, online: $online, timestamp: $timestamp")

        } catch (e: Exception) {
            logger.error("解析节点上线消息失败: ${e.message}", e)
        }
    }

    private fun handleProtocolInstanceLifecycleMessage(payload: String) {
        try {
            val json = objectMapper.readTree(payload)
            val instanceCode = json["instance_code"]?.asText()
            val state = json["state"]?.asText()
            val runtimeId = json["runtime_id"]?.asText()
            val tenantId = json["tenant_id"]?.asText()

            if (instanceCode.isNullOrBlank() || state.isNullOrBlank()) {
                logger.warn("协议实例状态消息中 instance_code 或 state 为空")
                return
            }

            if (tenantId.isNullOrBlank()) {
                logger.warn("协议实例状态消息中 tenant_id 为空")
                return
            }

            TenantUtils.execute(tenantId.toLong()) {
                protocolInstanceService.updateProtocolInstanceState(instanceCode, state, runtimeId)
                
                if (state == "STOPPED") {
                    val updatedDeviceCount = deviceService.updateDevicesOfflineByProtocolInstanceCode(instanceCode)
                    logger.info("协议实例离线，批量更新设备状态为离线 - instanceCode: $instanceCode, 更新数量: $updatedDeviceCount")
                }
            }
            logger.info("协议实例状态更新成功 - instanceCode: $instanceCode, state: $state, runtimeId: $runtimeId, tenantId: $tenantId")

        } catch (e: Exception) {
            logger.error("解析协议实例状态消息失败: ${e.message}", e)
        }
    }

    private fun handleDeviceOnlineMessage(payload: String) {
        try {
            val json = objectMapper.readTree(payload)
            // device_key 为空时 fallback 到 device_id
            val deviceKey = json["device_key"].safeText() ?: json["device_id"].safeText()
            val deviceId = json["device_id"].safeText()
            val nodeId = json["node_id"].safeText()
            val tenantId = json["tenant_id"].safeText()
            val macAddress = json["mac_address"].safeText()
            val productCode = json["product_code"].safeInt()
            val protocolInstanceCode = json["protocol_instance_code"].safeText()
            val ip = json["ip"].safeText()
            val onlineTime = json["online_time"].safeText()
            // 子设备关键字段
            val originalDeviceId = json["original_device_id"].safeText()
            val parentDeviceId = json["parent_device_id"].safeText()
            val parentProductCode = json["parent_product_code"].safeInt()
            val deviceType = json["device_type"].safeText()
            val deviceCategory = json["device_category"].safeText()
            val deviceTypeRaw = json["device_type_raw"].safeInt()
            val status = json["status"].safeText()
            val fault = json["fault"]?.asBoolean() ?: false
            val faultReason = json["fault_reason"].safeText()

            if (deviceKey.isNullOrBlank() || tenantId.isNullOrBlank()) {
                logger.warn("设备上线消息中 device_key/device_id 或 tenant_id 为空")
                return
            }

            TenantUtils.execute(tenantId.toLong()) {
                deviceService.syncDeviceOnline(
                    deviceKey,
                    deviceId,
                    nodeId,
                    macAddress,
                    productCode,
                    protocolInstanceCode,
                    ip,
                    onlineTime,
                    originalDeviceId,
                    parentDeviceId,
                    parentProductCode,
                    deviceType,
                    deviceCategory,
                    deviceTypeRaw,
                    status,
                    fault,
                    faultReason
                )

                // 落库设备消息（iot_device_log + 属性上报写 Redis），与设备同步解耦，失败不影响设备状态
                val onlineProductKey = resolveProductKey(null, productCode, deviceKey)
                try {
                    messageService.processMessage(
                        IotDeviceMessage.builder()
                            .productKey(onlineProductKey)
                            .deviceKey(deviceKey)
                            .type(IotDeviceMessageTypeEnum.STATE.type)
                            .identifier(IotDeviceMessageIdentifierEnum.STATE_ONLINE.identifier)
                            .reportTime(null)
                            .tenantId(tenantId.toLong())
                            .build()
                    )
                } catch (e: Exception) {
                    logger.warn("设备上线消息落库失败 deviceKey=$deviceKey: ${e.message}", e)
                }
            }
            logger.info("设备上线同步成功 - deviceKey: $deviceKey, serialNumber: $deviceId, nodeId: $nodeId, tenantId: $tenantId, deviceCategory: $deviceCategory, parentDeviceId: $parentDeviceId")

        } catch (e: Exception) {
            logger.error("解析设备上线消息失败: ${e.message}", e)
        }
    }

    private fun handleDeviceOfflineMessage(payload: String) {
        try {
            val json = objectMapper.readTree(payload)
            val deviceKey = json["device_key"].safeText()
            val nodeId = json["node_id"].safeText()
            val tenantId = json["tenant_id"].safeText()
            val offlineTime = json["offline_time"].safeText()

            if (deviceKey.isNullOrBlank() || tenantId.isNullOrBlank()) {
                logger.warn("设备离线消息中 device_key 或 tenant_id 为空")
                return
            }

            TenantUtils.execute(tenantId.toLong()) {
                deviceService.syncDeviceOffline(
                    deviceKey,
                    nodeId,
                    offlineTime
                )

                // 落库设备消息（iot_device_log），与设备同步解耦，失败不影响设备状态
                val offlineProductKey = resolveProductKey(null, null, deviceKey)
                try {
                    messageService.processMessage(
                        IotDeviceMessage.builder()
                            .productKey(offlineProductKey)
                            .deviceKey(deviceKey)
                            .type(IotDeviceMessageTypeEnum.STATE.type)
                            .identifier(IotDeviceMessageIdentifierEnum.STATE_OFFLINE.identifier)
                            .reportTime(null)
                            .tenantId(tenantId.toLong())
                            .build()
                    )
                } catch (e: Exception) {
                    logger.warn("设备离线消息落库失败 deviceKey=$deviceKey: ${e.message}", e)
                }
            }
            logger.info("设备离线同步成功 - deviceKey: $deviceKey, nodeId: $nodeId, tenantId: $tenantId")

        } catch (e: Exception) {
            logger.error("解析设备离线消息失败: ${e.message}", e)
        }
    }

    private fun handleDeviceSyncMessage(payload: String) {
        try {
            val json = objectMapper.readTree(payload)
            val nodeId = json["node_id"].safeText()
            val tenantId = json["tenant_id"].safeText()
            val devices = json["devices"]?.takeIf { it.isArray }?.map { deviceJson ->
                mapOf<String, Any?>(
                    "device_key" to deviceJson["device_key"].safeText(),
                    "device_id" to deviceJson["device_id"].safeText(),
                    "mac_address" to deviceJson["mac_address"].safeText(),
                    "product_code" to deviceJson["product_code"].safeInt(),
                    "protocol_instance_code" to deviceJson["protocol_instance_code"].safeText(),
                    "ip" to deviceJson["ip"].safeText(),
                    "state" to deviceJson["state"].safeInt(),
                    // 子设备关键字段
                    "original_device_id" to deviceJson["original_device_id"].safeText(),
                    "parent_device_id" to deviceJson["parent_device_id"].safeText(),
                    "parent_product_code" to deviceJson["parent_product_code"].safeInt(),
                    "device_type" to deviceJson["device_type"].safeText(),
                    "device_category" to deviceJson["device_category"].safeText(),
                    "device_type_raw" to deviceJson["device_type_raw"].safeInt(),
                    "status" to deviceJson["status"].safeText()
                )
            } ?: emptyList()

            if (nodeId.isNullOrBlank() || tenantId.isNullOrBlank()) {
                logger.warn("设备同步消息中 node_id 或 tenant_id 为空")
                return
            }

            TenantUtils.execute(tenantId.toLong()) {
                deviceService.syncDevices(nodeId, devices)
            }
            logger.info("设备批量同步成功 - nodeId: $nodeId, tenantId: $tenantId, 设备数量: ${devices.size}")

        } catch (e: Exception) {
            logger.error("解析设备同步消息失败: ${e.message}", e)
        }
    }

    private fun handleDeviceReportMessage(payload: String, type: String, identifier: String) {
        try {
            val json = objectMapper.readTree(payload)
            val deviceKey = json["device_key"].safeText() ?: json["device_id"].safeText()
            val tenantId = json["tenant_id"].safeText()
            val productKey = json["product_key"].safeText()
            val productCode = json["product_code"].safeInt()
            val reportTime = parseReportTime(json["report_time"])
            val data = extractReportData(json)

            if (deviceKey.isNullOrBlank() || tenantId.isNullOrBlank()) {
                logger.warn("设备上报消息中 device_key 或 tenant_id 为空，忽略")
                return
            }

            val resolvedProductKey = resolveProductKey(productKey, productCode, deviceKey)
            TenantUtils.execute(tenantId.toLong()) {
                try {
                    messageService.processMessage(
                        IotDeviceMessage.builder()
                            .productKey(resolvedProductKey)
                            .deviceKey(deviceKey)
                            .type(type)
                            .identifier(identifier)
                            .data(data)
                            .reportTime(reportTime)
                            .tenantId(tenantId.toLong())
                            .build()
                    )
                } catch (e: Exception) {
                    logger.warn("设备上报消息落库失败 deviceKey=$deviceKey: ${e.message}", e)
                }
            }
        } catch (e: Exception) {
            logger.warn("解析设备上报消息失败: ${e.message}", e)
        }
    }

    /**
     * 解析 productKey：优先用 payload 中的 product_key；否则用 product_code 经 IotProductService 反查；
     * 否则用 device_key 查设备拿到 product_code 再反查。
     * 任何一步失败都返回 null（由调用方决定是否记录，防御性避免 NOT NULL 崩溃）。
     */
    private fun resolveProductKey(productKey: String?, productCode: Int?, deviceKey: String?): String? {
        if (!productKey.isNullOrBlank()) return productKey
        val code = productCode
            ?: deviceKey?.let { deviceMapper.selectByDeviceKey(it)?.productCode?.toInt() }
        return code?.let { productService.getProductByCode(it)?.productKey }
    }

    /** 从上报消息中提取属性/事件数据 Map；兼容 properties / params / data 容器 */
    private fun extractReportData(json: com.fasterxml.jackson.databind.JsonNode): Any? {
        for (key in listOf("properties", "params", "data")) {
            val node = json[key]
            if (node != null && !node.isNull && node.isObject) {
                return objectMapper.convertValue(node, Map::class.java)
            }
        }
        return null
    }

    /** 解析上报时间：支持 epoch 秒；其余格式返回 null（由 service 回退到当前时间） */
    private fun parseReportTime(node: com.fasterxml.jackson.databind.JsonNode?): LocalDateTime? {
        if (node == null || node.isNull) return null
        val epoch = node.asLong(0)
        if (epoch != 0L) {
            return LocalDateTime.ofInstant(Instant.ofEpochSecond(epoch), ZoneId.systemDefault())
        }
        return null
    }

    @PreDestroy
    fun destroy() {
        mqttClient?.disconnect { ar ->
            if (ar.succeeded()) {
                logger.info("云端MQTT客户端已断开")
            } else {
                logger.error("断开MQTT连接失败: ${ar.cause().message}")
            }
        }
    }
}
