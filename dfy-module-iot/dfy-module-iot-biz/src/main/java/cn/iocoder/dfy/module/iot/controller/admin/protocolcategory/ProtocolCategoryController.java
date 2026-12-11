package cn.iocoder.dfy.module.iot.controller.admin.protocolcategory;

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

import cn.iocoder.dfy.module.iot.controller.admin.protocolcategory.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolcategory.ProtocolCategoryDO;
import cn.iocoder.dfy.module.iot.service.protocolcategory.ProtocolCategoryService;

@Tag(name = "管理后台 - 协议分类")
@RestController
@RequestMapping("/iot/protocol-category")
@Validated
public class ProtocolCategoryController {

    @Resource
    private ProtocolCategoryService protocolCategoryService;

    @PostMapping("/create")
    @Operation(summary = "创建协议分类")
    @PreAuthorize("@ss.hasPermission('iot:protocol-category:create')")
    public CommonResult<Long> createProtocolCategory(@Valid @RequestBody ProtocolCategorySaveReqVO createReqVO) {
        return success(protocolCategoryService.createProtocolCategory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新协议分类")
    @PreAuthorize("@ss.hasPermission('iot:protocol-category:update')")
    public CommonResult<Boolean> updateProtocolCategory(@Valid @RequestBody ProtocolCategorySaveReqVO updateReqVO) {
        protocolCategoryService.updateProtocolCategory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除协议分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:protocol-category:delete')")
    public CommonResult<Boolean> deleteProtocolCategory(@RequestParam("id") Long id) {
        protocolCategoryService.deleteProtocolCategory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得协议分类")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:protocol-category:query')")
    public CommonResult<ProtocolCategoryRespVO> getProtocolCategory(@RequestParam("id") Long id) {
        ProtocolCategoryDO protocolCategory = protocolCategoryService.getProtocolCategory(id);
        return success(BeanUtils.toBean(protocolCategory, ProtocolCategoryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得协议分类分页")
    @PreAuthorize("@ss.hasPermission('iot:protocol-category:query')")
    public CommonResult<PageResult<ProtocolCategoryRespVO>> getProtocolCategoryPage(@Valid ProtocolCategoryPageReqVO pageReqVO) {
        PageResult<ProtocolCategoryDO> pageResult = protocolCategoryService.getProtocolCategoryPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProtocolCategoryRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出协议分类 Excel")
    @PreAuthorize("@ss.hasPermission('iot:protocol-category:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProtocolCategoryExcel(@Valid ProtocolCategoryPageReqVO pageReqVO,
                                            HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProtocolCategoryDO> list = protocolCategoryService.getProtocolCategoryPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "协议分类.xls", "数据", ProtocolCategoryRespVO.class,
                BeanUtils.toBean(list, ProtocolCategoryRespVO.class));
    }

    @GetMapping("/get-by-categoryCode")
    @Operation(summary = "通过 categoryCode 获得协议分类")
    @Parameter(name = "categoryCode", description = "分类编码", required = true, example = "cat-100")
    @PreAuthorize("@ss.hasPermission('iot:protocol-category:query')")
    public CommonResult<ProtocolCategoryRespVO> getProtocolCategoryByCategoryCode(@RequestParam("categoryCode") String categoryCode) {
        ProtocolCategoryDO protocolCategory = protocolCategoryService.getProtocolCategoryByCategoryCode(categoryCode);
        return success(BeanUtils.toBean(protocolCategory, ProtocolCategoryRespVO.class));
    }

}