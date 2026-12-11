package cn.iocoder.dfy.module.iot.controller.admin.protocolinstance;

import cn.iocoder.dfy.module.iot.convert.protocol.ProtocolConvert;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolcategory.ProtocolCategoryDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocoldefinition.ProtocolDefinitionDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance.ProtocolInstanceKtDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolparser.ProtocolParserDO;
import cn.iocoder.dfy.module.iot.service.protocolcategory.ProtocolCategoryService;
import cn.iocoder.dfy.module.iot.service.protocoldefinition.ProtocolDefinitionService;
import cn.iocoder.dfy.module.iot.service.protocolparser.ProtocolParserService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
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
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo.*;
import cn.iocoder.dfy.module.iot.service.protocolinstance.ProtocolInstanceService;

@Tag(name = "管理后台 - 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护")
@RestController
@RequestMapping("/iot/protocol-instance")
@Validated
public class ProtocolInstanceController {

    @Resource
    private ProtocolInstanceService protocolInstanceService;

    @Resource
    private ProtocolDefinitionService protocolDefinitionService;

    @Resource
    private ProtocolCategoryService protocolCategoryService;

    @Resource
    private ProtocolParserService protocolParserService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 将JSON字符串转换为Map对象
     */
    private Map<String, Object> convertJsonToMap(String json) {
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (IOException e) {
            throw new RuntimeException("JSON转换失败", e);
        }
    }

    @PostMapping("/create")
    @Operation(summary = "创建协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护")
    @PreAuthorize("@ss.hasPermission('iot:protocol-instance:create')")
    public CommonResult<Long> createProtocolInstance(@Valid @RequestBody ProtocolInstanceSaveReqVO createReqVO) {
        return success(protocolInstanceService.createProtocolInstance(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护")
    @PreAuthorize("@ss.hasPermission('iot:protocol-instance:update')")
    public CommonResult<Boolean> updateProtocolInstance(@Valid @RequestBody ProtocolInstanceSaveReqVO updateReqVO) {
        protocolInstanceService.updateProtocolInstance(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:protocol-instance:delete')")
    public CommonResult<Boolean> deleteProtocolInstance(@RequestParam("id") Long id) {
        protocolInstanceService.deleteProtocolInstance(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:protocol-instance:query')")
    public CommonResult<ProtocolInstanceExtRespVO> getProtocolInstance(@RequestParam("id") Long id) {
        ProtocolInstanceKtDO protocolInstance = protocolInstanceService.getProtocolInstance(id);
        
        ProtocolDefinitionDO protocolDefinition = protocolDefinitionService.getProtocolDefinitionByProtocolCode(protocolInstance.getProtocolCode());
        ProtocolCategoryDO protocolCategory = null;
        if (protocolDefinition != null && protocolDefinition.getCategoryCode() != null && !protocolDefinition.getCategoryCode().trim().isEmpty()) {
            protocolCategory = protocolCategoryService.getProtocolCategoryByCategoryCode(protocolDefinition.getCategoryCode());
        }
        ProtocolParserDO protocolParser = null;
        if (protocolInstance.getParserCode() != null && !protocolInstance.getParserCode().trim().isEmpty()) {
            protocolParser = protocolParserService.getProtocolParserByParserCode(protocolInstance.getParserCode());
        }
        
        ProtocolInstanceExtRespVO result = ProtocolConvert.INSTANCE.convert(protocolInstance, protocolDefinition, protocolCategory, protocolParser);
        
        if (result.getParser() != null && protocolParser != null) {
            result.getParser().setFieldSchema(convertJsonToMap(protocolParser.getFieldSchema()));
            result.getParser().setCommandMapping(convertJsonToMap(protocolParser.getCommandMapping()));
        }
        
        return success(result);
    }

    @GetMapping("/page")
    @Operation(summary = "获得协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护分页")
    @PreAuthorize("@ss.hasPermission('iot:protocol-instance:query')")
    public CommonResult<PageResult<ProtocolInstanceExtRespVO>> getProtocolInstancePage(@Valid ProtocolInstancePageReqVO pageReqVO) {
        PageResult<ProtocolInstanceKtDO> pageResult = protocolInstanceService.getProtocolInstancePage(pageReqVO);
        List<ProtocolInstanceKtDO> doList = pageResult.getList();
        List<ProtocolInstanceExtRespVO> list = new java.util.ArrayList<>();
        for (ProtocolInstanceKtDO protocolInstance : doList) {
            ProtocolDefinitionDO protocolDefinition = protocolDefinitionService.getProtocolDefinitionByProtocolCode(protocolInstance.getProtocolCode());
            ProtocolCategoryDO protocolCategory = null;
            if (protocolDefinition != null && protocolDefinition.getCategoryCode() != null && !protocolDefinition.getCategoryCode().trim().isEmpty()) {
                protocolCategory = protocolCategoryService.getProtocolCategoryByCategoryCode(protocolDefinition.getCategoryCode());
            }
            ProtocolParserDO protocolParser = null;
            if (protocolInstance.getParserCode() != null && !protocolInstance.getParserCode().trim().isEmpty()) {
                protocolParser = protocolParserService.getProtocolParserByParserCode(protocolInstance.getParserCode());
            }
            ProtocolInstanceExtRespVO vo = ProtocolConvert.INSTANCE.convert(protocolInstance, protocolDefinition, protocolCategory, protocolParser);
            if (vo.getParser() != null && protocolParser != null) {
                vo.getParser().setFieldSchema(convertJsonToMap(protocolParser.getFieldSchema()));
                vo.getParser().setCommandMapping(convertJsonToMap(protocolParser.getCommandMapping()));
            }
            list.add(vo);
        }
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护 Excel")
    @PreAuthorize("@ss.hasPermission('iot:protocol-instance:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProtocolInstanceExcel(@Valid ProtocolInstancePageReqVO pageReqVO,
                                            HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProtocolInstanceKtDO> list = protocolInstanceService.getProtocolInstancePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护.xls", "数据", ProtocolInstanceRespVO.class,
                BeanUtils.toBean(list, ProtocolInstanceRespVO.class));
    }


    @GetMapping("/list")
    @Operation(summary = "获得协议运行实例表")
    public CommonResult<List<ProtocolInstanceExtRespVO>> getProtocolInstanceList() {
        ProtocolInstanceListReqVO reqVO = new ProtocolInstanceListReqVO();
        List<ProtocolInstanceKtDO> resultList = protocolInstanceService.getProtocolInstanceList(reqVO);
        
        List<ProtocolInstanceExtRespVO> voList = new java.util.ArrayList<>();
        for (ProtocolInstanceKtDO protocolInstance : resultList) {
            ProtocolDefinitionDO protocolDefinition = protocolDefinitionService.getProtocolDefinitionByProtocolCode(protocolInstance.getProtocolCode());
            ProtocolCategoryDO protocolCategory = null;
            if (protocolDefinition != null && protocolDefinition.getCategoryCode() != null && !protocolDefinition.getCategoryCode().trim().isEmpty()) {
                protocolCategory = protocolCategoryService.getProtocolCategoryByCategoryCode(protocolDefinition.getCategoryCode());
            }
            ProtocolParserDO protocolParser = null;
            if (protocolInstance.getParserCode() != null && !protocolInstance.getParserCode().trim().isEmpty()) {
                protocolParser = protocolParserService.getProtocolParserByParserCode(protocolInstance.getParserCode());
            }
            ProtocolInstanceExtRespVO vo = ProtocolConvert.INSTANCE.convert(protocolInstance, protocolDefinition, protocolCategory, protocolParser);
            if (vo.getParser() != null && protocolParser != null) {
                vo.getParser().setFieldSchema(convertJsonToMap(protocolParser.getFieldSchema()));
                vo.getParser().setCommandMapping(convertJsonToMap(protocolParser.getCommandMapping()));
            }
            voList.add(vo);
        }
        
        return success(voList);
    }

    // java
    @GetMapping("/get-by-instanceCode")
    @Operation(summary = "通过 instanceCode 获得协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护")
    @Parameter(name = "instanceCode", description = "实例编码", required = true, example = "inst-1024")
    @PreAuthorize("@ss.hasPermission('iot:protocol-instance:query')")
    public CommonResult<ProtocolInstanceExtRespVO> getInstanceByInstanceCode(@RequestParam("instanceCode") String instanceCode) {
        if (instanceCode == null || instanceCode.trim().isEmpty()) {
            return CommonResult.error(400, "实例编码不能为空");
        }

        ProtocolInstanceKtDO protocolInstance = protocolInstanceService.getProtocolInstanceByInstanceCode(instanceCode);
        if (protocolInstance == null) {
            return CommonResult.error(404, "协议实例不存在");
        }

        ProtocolDefinitionDO protocolDefinition = protocolDefinitionService.getProtocolDefinitionByProtocolCode(protocolInstance.getProtocolCode());
        if (protocolDefinition == null) {
            return CommonResult.error(404, "协议定义不存在");
        }

        ProtocolCategoryDO protocolCategory = null;
        if (protocolDefinition.getCategoryCode() != null && !protocolDefinition.getCategoryCode().trim().isEmpty()) {
            protocolCategory = protocolCategoryService.getProtocolCategoryByCategoryCode(protocolDefinition.getCategoryCode());
        }

        ProtocolParserDO protocolParser = null;
        if (protocolInstance.getParserCode() != null && !protocolInstance.getParserCode().trim().isEmpty()) {
            protocolParser = protocolParserService.getProtocolParserByParserCode(protocolInstance.getParserCode());
        }

        ProtocolInstanceExtRespVO result = ProtocolConvert.INSTANCE.convert(protocolInstance, protocolDefinition, protocolCategory, protocolParser);
        
        if (result.getParser() != null && protocolParser != null) {
            result.getParser().setFieldSchema(convertJsonToMap(protocolParser.getFieldSchema()));
            result.getParser().setCommandMapping(convertJsonToMap(protocolParser.getCommandMapping()));
        }
        
        return success(result);
    }


    @PutMapping("/updateHeartbeat")
    @PermitAll
    @Operation(summary = "更新协议实例心跳和运行状态")
    public CommonResult<Boolean> updateHeartbeat(@Valid @RequestBody HeartbeatReqVO heartbeatReqVO) {
        protocolInstanceService.updateHeartbeat(heartbeatReqVO);
        return success(true);
    }

}