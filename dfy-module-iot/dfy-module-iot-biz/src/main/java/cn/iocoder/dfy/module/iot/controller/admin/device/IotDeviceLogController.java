package cn.iocoder.dfy.module.iot.controller.admin.device;

import cn.iocoder.dfy.module.iot.controller.admin.device.vo.log.IotDeviceLogPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.log.IotDeviceLogRespVO;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.log.IotDeviceLogSaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceLogDO;
import cn.iocoder.dfy.module.iot.service.data.IotDeviceLogService;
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

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import static cn.iocoder.dfy.framework.apilog.core.enums.OperateTypeEnum.*;

@Tag(name = "管理后台 - 设备日志")
@RestController
@RequestMapping("/iot/device/log")
@Validated
public class IotDeviceLogController {

    @Resource
    private IotDeviceLogService deviceLogService;

    @PostMapping("/create")
    @Operation(summary = "创建设备日志")
    @PreAuthorize("@ss.hasPermission('iot:device-log:create')")
    public CommonResult<String> createDeviceLog(@Valid @RequestBody IotDeviceLogSaveReqVO createReqVO) {
        return success(deviceLogService.createDeviceLog(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新设备日志")
    @PreAuthorize("@ss.hasPermission('iot:device-log:update')")
    public CommonResult<Boolean> updateDeviceLog(@Valid @RequestBody IotDeviceLogSaveReqVO updateReqVO) {
        deviceLogService.updateDeviceLog(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除设备日志")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:device-log:delete')")
    public CommonResult<Boolean> deleteDeviceLog(@RequestParam("id") String id) {
        deviceLogService.deleteDeviceLog(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得设备日志")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:device-log:query')")
    public CommonResult<IotDeviceLogRespVO> getDeviceLog(@RequestParam("id") String id) {
        IotDeviceLogDO deviceLog = deviceLogService.getDeviceLog(id);
        return success(BeanUtils.toBean(deviceLog, IotDeviceLogRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得设备日志分页")
    @PreAuthorize("@ss.hasPermission('iot:device-log:query')")
    public CommonResult<PageResult<IotDeviceLogRespVO>> getDeviceLogPage(@Valid IotDeviceLogPageReqVO pageReqVO) {
        PageResult<IotDeviceLogDO> pageResult = deviceLogService.getDeviceLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, IotDeviceLogRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出设备日志 Excel")
    @PreAuthorize("@ss.hasPermission('iot:device-log:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDeviceLogExcel(@Valid IotDeviceLogPageReqVO pageReqVO,
                                     HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<IotDeviceLogDO> list = deviceLogService.getDeviceLogPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "设备日志.xls", "数据", IotDeviceLogRespVO.class,
                BeanUtils.toBean(list, IotDeviceLogRespVO.class));
    }

}