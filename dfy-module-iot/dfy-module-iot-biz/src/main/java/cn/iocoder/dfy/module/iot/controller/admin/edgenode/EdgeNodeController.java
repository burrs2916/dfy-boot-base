package cn.iocoder.dfy.module.iot.controller.admin.edgenode;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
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
import cn.iocoder.dfy.module.iot.controller.admin.edgenode.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.edgenode.EdgeNodeDO;
import cn.iocoder.dfy.module.iot.service.edgenode.EdgeNodeService;

@Tag(name = "管理后台 - 节点信息")
@RestController
@RequestMapping("/iot/edge-node")
@Validated
public class EdgeNodeController {

    @Resource
    private EdgeNodeService edgeNodeService;

    @PostMapping("/create")
    @Operation(summary = "创建节点信息")
    @PreAuthorize("@ss.hasPermission('iot:edge-node:create')")
    public CommonResult<Long> createEdgeNode(@Valid @RequestBody EdgeNodeSaveReqVO createReqVO) {
        return success(edgeNodeService.createEdgeNode(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新节点信息")
    @PreAuthorize("@ss.hasPermission('iot:edge-node:update')")
    public CommonResult<Boolean> updateEdgeNode(@Valid @RequestBody EdgeNodeSaveReqVO updateReqVO) {
        edgeNodeService.updateEdgeNode(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除节点信息")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:edge-node:delete')")
    public CommonResult<Boolean> deleteEdgeNode(@RequestParam("id") Long id) {
        edgeNodeService.deleteEdgeNode(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得节点信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:edge-node:query')")
    public CommonResult<EdgeNodeRespVO> getEdgeNode(@RequestParam("id") Long id) {
        EdgeNodeDO edgeNode = edgeNodeService.getEdgeNode(id);
        return success(BeanUtils.toBean(edgeNode, EdgeNodeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得节点信息分页")
    @PreAuthorize("@ss.hasPermission('iot:edge-node:query')")
    public CommonResult<PageResult<EdgeNodeRespVO>> getEdgeNodePage(@Valid EdgeNodePageReqVO pageReqVO) {
        PageResult<EdgeNodeDO> pageResult = edgeNodeService.getEdgeNodePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, EdgeNodeRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获取节点列表（下拉选择用）")
    public CommonResult<List<EdgeNodeRespVO>> getEdgeNodeList() {
        List<EdgeNodeDO> list = edgeNodeService.getEdgeNodeList();
        return success(BeanUtils.toBean(list, EdgeNodeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出节点信息 Excel")
    @PreAuthorize("@ss.hasPermission('iot:edge-node:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportEdgeNodeExcel(@Valid EdgeNodePageReqVO pageReqVO,
                                    HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<EdgeNodeDO> list = edgeNodeService.getEdgeNodePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "节点信息.xls", "数据", EdgeNodeRespVO.class,
                BeanUtils.toBean(list, EdgeNodeRespVO.class));
    }

}