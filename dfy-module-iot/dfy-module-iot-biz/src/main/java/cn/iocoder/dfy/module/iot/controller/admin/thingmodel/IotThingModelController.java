package cn.iocoder.dfy.module.iot.controller.admin.thingmodel;

import cn.iocoder.dfy.module.iot.dal.dataobject.thingmodel.IotThingModelDO;
import cn.iocoder.dfy.module.iot.service.thingmodel.IotThingModelService;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import java.util.*;
import java.io.IOException;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.CommonResult;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import static cn.iocoder.dfy.framework.common.pojo.CommonResult.success;
import cn.iocoder.dfy.framework.excel.core.util.ExcelUtils;
import cn.iocoder.dfy.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.dfy.framework.apilog.core.enums.OperateTypeEnum.*;
import cn.iocoder.dfy.module.iot.controller.admin.thingmodel.vo.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

@Tag(name = "管理后台 - 物模型功能")
@RestController
@RequestMapping("/iot/thing-model")
@Validated
public class IotThingModelController {

    @Resource
    private IotThingModelService thingModelService;

    @PostMapping("/create")
    @Operation(summary = "创建物模型功能")
    @PreAuthorize("@ss.hasPermission('iot:thing-model:create')")
    public CommonResult<Long> createThingModel(@Valid @RequestBody IotThingModelSaveReqVO createReqVO) {
        return success(thingModelService.createThingModel(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新物模型功能")
    @PreAuthorize("@ss.hasPermission('iot:thing-model:update')")
    public CommonResult<Boolean> updateThingModel(@Valid @RequestBody IotThingModelSaveReqVO  updateReqVO) {
        thingModelService.updateThingModel(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除物模型功能")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:thing-model:delete')")
    public CommonResult<Boolean> deleteThingModel(@RequestParam("id") Long id) {
        thingModelService.deleteThingModel(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得物模型功能")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:thing-model:query')")
    public CommonResult<IotThingModelRespVO> getThingModel(@RequestParam("id") Long id) {
        IotThingModelDO thingModel = thingModelService.getThingModel(id);
        return success(BeanUtils.toBean(thingModel, IotThingModelRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得物模型功能分页")
    @PreAuthorize("@ss.hasPermission('iot:thing-model:query')")
    public CommonResult<PageResult<IotThingModelRespVO>> getThingModelPage(@Valid IotThingModelPageReqVO pageReqVO) {
        PageResult<IotThingModelDO> pageResult = thingModelService.getThingModelPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, IotThingModelRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出物模型功能 Excel")
    @PreAuthorize("@ss.hasPermission('iot:thing-model:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportThingModelExcel(@Valid IotThingModelPageReqVO pageReqVO,
                                      HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<IotThingModelDO> list = thingModelService.getThingModelPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "物模型功能.xls", "数据", IotThingModelRespVO.class,
                BeanUtils.toBean(list, IotThingModelRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得产品物模型列表")
    @PreAuthorize("@ss.hasPermission('iot:thing-model:query')")
    public CommonResult<List<IotThingModelRespVO>> getThingModelListByProductId(@Valid IotThingModelListReqVO reqVO) {
        List<IotThingModelDO> list = thingModelService.getThingModelList(reqVO);
        return success(BeanUtils.toBean(list, IotThingModelRespVO.class));
    }

}