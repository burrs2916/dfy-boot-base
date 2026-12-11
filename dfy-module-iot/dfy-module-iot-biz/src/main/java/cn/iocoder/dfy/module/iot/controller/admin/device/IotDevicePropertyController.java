package cn.iocoder.dfy.module.iot.controller.admin.device;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.dfy.framework.common.pojo.CommonResult;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.data.IotDevicePropertyRespVO;
import cn.iocoder.dfy.module.iot.controller.admin.thingmodel.model.ThingModelProperty;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDevicePropertyDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.thingmodel.IotThingModelDO;
import cn.iocoder.dfy.module.iot.service.data.IotDevicePropertyService;
import cn.iocoder.dfy.module.iot.service.device.IotDeviceService;
import cn.iocoder.dfy.module.iot.service.product.IotProductService;
import cn.iocoder.dfy.module.iot.service.thingmodel.IotThingModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import static cn.iocoder.dfy.framework.common.pojo.CommonResult.success;
import static cn.iocoder.dfy.framework.common.util.collection.CollectionUtils.convertList;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Tag(name = "管理后台 - IoT 设备属性")
@RestController
@RequestMapping("/iot/device/property")
@Validated
public class IotDevicePropertyController {

    @Resource
    private IotDevicePropertyService devicePropertyService;
    @Resource
    private IotThingModelService thingModelService;
    @Resource
    private IotDeviceService deviceService;
    @Resource
    private IotProductService productService;

    @GetMapping("/latest")
    @Operation(summary = "获取设备属性最新属性")
    @Parameters({
            @Parameter(name = "deviceId", description = "设备编号", required = true),
            @Parameter(name = "identifier", description = "标识符"),
            @Parameter(name = "name", description = "名称")
    })
    @PreAuthorize("@ss.hasPermission('iot:device:property-query')")
    public CommonResult<List<IotDevicePropertyRespVO>> getLatestDeviceProperties(
            @RequestParam("deviceId") Long deviceId,
            @RequestParam(value = "identifier", required = false) String identifier,
            @RequestParam(value = "name", required = false) String name) {
        Map<String, IotDevicePropertyDO> properties = devicePropertyService.getLatestDeviceProperties(deviceId);

        IotDeviceDO device = deviceService.getDevice(deviceId);
        Assert.notNull(device, "设备不存在");
        IotProductDO product = productService.getProductByCode(device.getProductCode().intValue());
        Assert.notNull(product, "产品不存在");
        List<IotThingModelDO> thingModels = thingModelService.getThingModelListByProductId(product.getId());
        return success(convertList(properties.entrySet(), entry -> {
            IotThingModelDO thingModel = CollUtil.findOne(thingModels,
                    item -> item.getIdentifier().equals(entry.getKey()));
            if (thingModel == null || thingModel.getProperty() == null) {
                return null;
            }
            if (StrUtil.isNotEmpty(identifier) && !StrUtil.contains(thingModel.getIdentifier(), identifier)) {
                return null;
            }
            if (StrUtil.isNotEmpty(name) && !StrUtil.contains(thingModel.getName(), name)) {
                return null;
            }
            IotDevicePropertyDO property = entry.getValue();
            return new IotDevicePropertyRespVO().setProperty(thingModel.getProperty())
                    .setValue(property.getValue()).setUpdateTime(LocalDateTimeUtil.toEpochMilli(property.getUpdateTime()));
        }));
    }

}
