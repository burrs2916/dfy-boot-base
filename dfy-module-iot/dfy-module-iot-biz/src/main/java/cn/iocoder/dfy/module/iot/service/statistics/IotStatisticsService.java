package cn.iocoder.dfy.module.iot.service.statistics;

import cn.iocoder.dfy.module.iot.controller.admin.statistics.vo.IotStatisticsSummaryRespVO;

/**
 * IoT 统计 Service 接口
 *
 * @author dfy
 */
public interface IotStatisticsService {

    /**
     * 获取 IoT 全局统计（分类 / 产品 / 设备 / 消息计数 + 在线离线未激活 + 分类设备分布）
     *
     * @return 全局统计
     */
    IotStatisticsSummaryRespVO getSummary();

}
