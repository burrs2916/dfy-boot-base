package cn.iocoder.dfy.module.iot.controller.admin.protocoldefinition;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.constraints.*;
import javax.validation.*;
import javax.servlet.http.*;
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

import cn.iocoder.dfy.module.iot.controller.admin.protocoldefinition.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocoldefinition.ProtocolDefinitionDO;
import cn.iocoder.dfy.module.iot.service.protocoldefinition.ProtocolDefinitionService;

@Tag(name = "管理后台 - 协议定义")
@RestController
@RequestMapping("/iot/protocol-definition")
@Validated
public class ProtocolDefinitionController {

    @Resource
    private ProtocolDefinitionService protocolDefinitionService;

    @PostMapping("/create")
    @Operation(summary = "创建协议定义")
    @PreAuthorize("@ss.hasPermission('iot:protocol-definition:create')")
    public CommonResult<Long> createProtocolDefinition(@Valid @RequestBody ProtocolDefinitionSaveReqVO createReqVO) {
        return success(protocolDefinitionService.createProtocolDefinition(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新协议定义")
    @PreAuthorize("@ss.hasPermission('iot:protocol-definition:update')")
    public CommonResult<Boolean> updateProtocolDefinition(@Valid @RequestBody ProtocolDefinitionSaveReqVO updateReqVO) {
        protocolDefinitionService.updateProtocolDefinition(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除协议定义")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:protocol-definition:delete')")
    public CommonResult<Boolean> deleteProtocolDefinition(@RequestParam("id") Long id) {
        protocolDefinitionService.deleteProtocolDefinition(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得协议定义")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:protocol-definition:query')")
    public CommonResult<ProtocolDefinitionRespVO> getProtocolDefinition(@RequestParam("id") Long id) {
        ProtocolDefinitionDO protocolDefinition = protocolDefinitionService.getProtocolDefinition(id);
        return success(BeanUtils.toBean(protocolDefinition, ProtocolDefinitionRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得协议定义分页")
    @PreAuthorize("@ss.hasPermission('iot:protocol-definition:query')")
    public CommonResult<PageResult<ProtocolDefinitionRespVO>> getProtocolDefinitionPage(@Valid ProtocolDefinitionPageReqVO pageReqVO) {
        PageResult<ProtocolDefinitionDO> pageResult = protocolDefinitionService.getProtocolDefinitionPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProtocolDefinitionRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出协议定义 Excel")
    @PreAuthorize("@ss.hasPermission('iot:protocol-definition:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProtocolDefinitionExcel(@Valid ProtocolDefinitionPageReqVO pageReqVO,
                                              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProtocolDefinitionDO> list = protocolDefinitionService.getProtocolDefinitionPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "协议定义.xls", "数据", ProtocolDefinitionRespVO.class,
                BeanUtils.toBean(list, ProtocolDefinitionRespVO.class));
    }

    @GetMapping("/get-by-protocolCode")
    @Operation(summary = "通过 protocolCode 获得协议定义")
    @Parameter(name = "protocolCode", description = "协议编码", required = true, example = "proto-100")
    @PreAuthorize("@ss.hasPermission('iot:protocol-definition:query')")
    public CommonResult<ProtocolDefinitionRespVO> getProtocolDefinitionByProtocolCode(@RequestParam("protocolCode") String protocolCode) {
        ProtocolDefinitionDO protocolDefinition = protocolDefinitionService.getProtocolDefinitionByProtocolCode(protocolCode);
        return success(BeanUtils.toBean(protocolDefinition, ProtocolDefinitionRespVO.class));
    }

}