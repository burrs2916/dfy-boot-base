package cn.iocoder.dfy.module.iot.service.statistics;

import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.module.iot.controller.admin.statistics.vo.IotStatisticsSummaryRespVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceLogDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductCategoryDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductDO;
import cn.iocoder.dfy.module.iot.dal.mysql.device.IotDeviceLogMapper;
import cn.iocoder.dfy.module.iot.dal.mysql.device.IotDeviceMapper;
import cn.iocoder.dfy.module.iot.dal.mysql.product.IotProductCategoryMapper;
import cn.iocoder.dfy.module.iot.dal.mysql.product.IotProductMapper;
import cn.iocoder.dfy.module.iot.enums.device.IotDeviceStateEnum;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * IoT 统计 Service 实现类
 *
 * 统计口径说明：
 * 1. 设备计数基于 iot_device 表，@TableLogic 自动过滤 deleted=1（物理删除改动前残留的软删行已不含在内）。
 * 2. 设备状态计数：运行时（边缘计算/当前系统）统一把离线写成 state=0（与 IotDeviceStateEnum.INACTIVE 枚举值重合），
 *    故「离线设备数」按 state=0 统计，与写库口径保持一致；「未激活」同样按 INACTIVE(0) 统计，
 *    因此离线场景下两者数值相同属已知口径，如需区分"从未上线/未激活"需另行定义（不在本次范围）。
 * 3. 设备消息量基于 iot_device_log 表（租户插件自动注入 tenant_id）。
 *
 * 注意：按时间分桶的设备消息上下行统计不在此处实现——该能力由主仓（IdeaProjects/dfy-boot-base）
 * 的 GET /iot/statistics/get-log-summary 提供（参数毫秒时间戳，返回单键对象数组）。
 *
 * @author dfy
 */
@Service
@Validated
public class IotStatisticsServiceImpl implements IotStatisticsService {

    @Resource
    private IotDeviceMapper deviceMapper;
    @Resource
    private IotProductMapper productMapper;
    @Resource
    private IotProductCategoryMapper productCategoryMapper;
    @Resource
    private IotDeviceLogMapper deviceLogMapper;

    @Override
    public IotStatisticsSummaryRespVO getSummary() {
        IotStatisticsSummaryRespVO resp = new IotStatisticsSummaryRespVO();

        // 今日零点，用于"今日新增"过滤
        LocalDateTime beginOfToday = LocalDate.now().atStartOfDay();

        // 分类计数
        resp.setProductCategoryCount(toInt(productCategoryMapper.selectCount(new LambdaQueryWrapperX<IotProductCategoryDO>())));
        resp.setProductCategoryTodayCount(toInt(productCategoryMapper.selectCount(
                new LambdaQueryWrapperX<IotProductCategoryDO>().ge(IotProductCategoryDO::getCreateTime, beginOfToday))));

        // 产品计数
        resp.setProductCount(toInt(productMapper.selectCount(new LambdaQueryWrapperX<IotProductDO>())));
        resp.setProductTodayCount(toInt(productMapper.selectCount(
                new LambdaQueryWrapperX<IotProductDO>().ge(IotProductDO::getCreateTime, beginOfToday))));

        // 设备计数（deleted=0 由 @TableLogic 自动过滤）
        resp.setDeviceCount(toInt(deviceMapper.selectCount(new LambdaQueryWrapperX<IotDeviceDO>())));
        resp.setDeviceTodayCount(toInt(deviceMapper.selectCount(
                new LambdaQueryWrapperX<IotDeviceDO>().ge(IotDeviceDO::getCreateTime, beginOfToday))));

        // 设备状态计数（严格按枚举）
        resp.setDeviceOnlineCount(toInt(deviceMapper.selectCount(
                new LambdaQueryWrapperX<IotDeviceDO>().eq(IotDeviceDO::getState, IotDeviceStateEnum.ONLINE.getState()))));
        // 离线与写库口径一致：边缘计算/当前系统把离线统一写成 state=0（= IotDeviceStateEnum.INACTIVE 枚举值），
        // 故按 0 统计；历史上 OFFLINE(2) 从未被写入，若按 2 统计离线数恒为 0。
        resp.setDeviceOfflineCount(toInt(deviceMapper.selectCount(
                new LambdaQueryWrapperX<IotDeviceDO>().eq(IotDeviceDO::getState, IotDeviceStateEnum.INACTIVE.getState()))));
        resp.setDeviceInactiveCount(toInt(deviceMapper.selectCount(
                new LambdaQueryWrapperX<IotDeviceDO>().eq(IotDeviceDO::getState, IotDeviceStateEnum.INACTIVE.getState()))));

        // 消息计数
        resp.setDeviceMessageCount(toInt(deviceLogMapper.selectCount(new LambdaQueryWrapperX<IotDeviceLogDO>())));
        resp.setDeviceMessageTodayCount(toInt(deviceLogMapper.selectCount(
                new LambdaQueryWrapperX<IotDeviceLogDO>().ge(IotDeviceLogDO::getCreateTime, beginOfToday))));

        // 各产品分类的设备数量
        resp.setProductCategoryDeviceCounts(buildProductCategoryDeviceCounts());

        return resp;
    }

    // ===================== 私有辅助 =====================

    /**
     * 设备 → productCode → categoryId → 分类名，聚合各分类设备数
     */
    private Map<String, Integer> buildProductCategoryDeviceCounts() {
        // 1. 统计每个 productCode 的设备数
        List<IotDeviceDO> devices = deviceMapper.selectList(new LambdaQueryWrapperX<IotDeviceDO>());
        Map<Long, Integer> productCodeCount = new HashMap<>();
        for (IotDeviceDO device : devices) {
            if (device.getProductCode() == null) {
                continue;
            }
            productCodeCount.merge(device.getProductCode(), 1, Integer::sum);
        }

        // 2. productCode → categoryId
        List<IotProductDO> products = productMapper.selectList(new LambdaQueryWrapperX<IotProductDO>());
        Map<Long, Long> productCodeToCategory = new HashMap<>();
        for (IotProductDO product : products) {
            if (product.getProductCode() == null) {
                continue;
            }
            productCodeToCategory.put(Long.valueOf(product.getProductCode()), product.getCategoryId());
        }

        // 3. categoryId → 分类名
        List<IotProductCategoryDO> categories = productCategoryMapper.selectList(new LambdaQueryWrapperX<IotProductCategoryDO>());
        Map<Long, String> categoryIdToName = new HashMap<>();
        for (IotProductCategoryDO category : categories) {
            categoryIdToName.put(category.getId(), category.getName());
        }

        // 4. 聚合
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> entry : productCodeCount.entrySet()) {
            Long categoryId = productCodeToCategory.get(entry.getKey());
            String name = categoryId != null ? categoryIdToName.getOrDefault(categoryId, "未分类") : "未分类";
            result.merge(name, entry.getValue(), Integer::sum);
        }
        return result;
    }

    private Integer toInt(long value) {
        return (int) value;
    }

}
