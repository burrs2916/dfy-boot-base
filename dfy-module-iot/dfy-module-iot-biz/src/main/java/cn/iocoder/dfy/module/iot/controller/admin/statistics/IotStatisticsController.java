package cn.iocoder.dfy.module.iot.controller.admin.statistics;

import cn.iocoder.dfy.framework.common.pojo.CommonResult;
import cn.iocoder.dfy.module.iot.controller.admin.statistics.vo.IotStatisticsSummaryRespVO;
import cn.iocoder.dfy.module.iot.service.statistics.IotStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;

import static cn.iocoder.dfy.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - IoT 统计
 *
 * 注意：设备消息上下行趋势（按时间分桶）不在此处提供，
 * 由主仓（IdeaProjects/dfy-boot-base）的 GET /iot/statistics/get-log-summary 承载，
 * 前端 src/api/iot/statistics/index.ts 已对齐该契约。
 *
 * @author dfy
 */
@Tag(name = "管理后台 - IoT 统计")
@RestController
@RequestMapping("/iot/statistics")
@Validated
public class IotStatisticsController {

    @Resource
    private IotStatisticsService statisticsService;

    @GetMapping("/get-summary")
    @Operation(summary = "获取 IoT 全局统计")
    @PermitAll
    public CommonResult<IotStatisticsSummaryRespVO> getSummary() {
        return success(statisticsService.getSummary());
    }

}
