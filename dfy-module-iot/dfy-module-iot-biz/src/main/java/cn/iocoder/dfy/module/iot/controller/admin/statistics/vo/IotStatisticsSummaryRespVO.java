package cn.iocoder.dfy.module.iot.controller.admin.statistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * IoT 全局统计 Response VO
 *
 * 字段与前端 src/api/iot/statistics/index.ts 的 IotStatisticsSummaryRespVO 严格对齐
 */
@Schema(description = "IoT 全局统计 Response VO")
@Data
public class IotStatisticsSummaryRespVO {

    @Schema(description = "产品分类数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer productCategoryCount;

    @Schema(description = "产品数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer productCount;

    @Schema(description = "设备数量（仅统计未删除）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer deviceCount;

    @Schema(description = "设备消息数量（iot_device_log 行数）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer deviceMessageCount;

    @Schema(description = "今日新增产品分类数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer productCategoryTodayCount;

    @Schema(description = "今日新增产品数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer productTodayCount;

    @Schema(description = "今日新增设备数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer deviceTodayCount;

    @Schema(description = "今日新增设备消息数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer deviceMessageTodayCount;

    @Schema(description = "在线设备数量（state=1）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer deviceOnlineCount;

    @Schema(description = "离线设备数量（state=2）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer deviceOfflineCount;

    @Schema(description = "未激活设备数量（state=0）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer deviceInactiveCount;

    @Schema(description = "各产品分类下的设备数量，key=分类名称，value=设备数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, Integer> productCategoryDeviceCounts;

}
