package cn.iocoder.dfy.module.iot.controller.admin.protocolparser;

import cn.iocoder.dfy.framework.common.pojo.CommonResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.framework.excel.core.util.ExcelUtils;
import cn.iocoder.dfy.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.dfy.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.dfy.module.iot.controller.admin.protocolparser.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolparser.ProtocolParserDO;
import cn.iocoder.dfy.module.iot.service.protocolparser.ProtocolParserService;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.dfy.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 协议解析器配置表 - 支持动态协议解析")
@RestController
@RequestMapping("/iot/protocol-parser")
@Validated
public class ProtocolParserController {

    @Resource
    private ProtocolParserService protocolParserService;

    @Resource
    private ObjectMapper objectMapper;

    @PostMapping("/create")
    @Operation(summary = "创建协议解析器配置表 - 支持动态协议解析")
    @PreAuthorize("@ss.hasPermission('iot:protocol-parser:create')")
    public CommonResult<Long> createProtocolParser(@Valid @RequestBody ProtocolParserSaveReqVO createReqVO) {
        return success(protocolParserService.createProtocolParser(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新协议解析器配置表 - 支持动态协议解析")
    @PreAuthorize("@ss.hasPermission('iot:protocol-parser:update')")
    public CommonResult<Boolean> updateProtocolParser(@Valid @RequestBody ProtocolParserSaveReqVO updateReqVO) {
        protocolParserService.updateProtocolParser(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除协议解析器配置表 - 支持动态协议解析")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:protocol-parser:delete')")
    public CommonResult<Boolean> deleteProtocolParser(@RequestParam("id") Long id) {
        protocolParserService.deleteProtocolParser(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得协议解析器配置表 - 支持动态协议解析")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:protocol-parser:query')")
    public CommonResult<ProtocolParserRespVO> getProtocolParser(@RequestParam("id") Long id) {
        ProtocolParserDO protocolParser = protocolParserService.getProtocolParser(id);
        ProtocolParserRespVO respVO = new ProtocolParserRespVO();
        respVO.setId(protocolParser.getId());
        respVO.setCreateTime(protocolParser.getCreateTime());
        respVO.setParserCode(protocolParser.getParserCode());
        respVO.setParserName(protocolParser.getParserName());
        respVO.setDescription(protocolParser.getDescription());
        respVO.setFrameDetection(protocolParser.getFrameDetection());
        respVO.setHeaderHex(protocolParser.getHeaderHex());
        respVO.setHeaderLength(protocolParser.getHeaderLength());
        respVO.setTrailerHex(protocolParser.getTrailerHex());
        respVO.setLengthFieldOffset(protocolParser.getLengthFieldOffset());
        respVO.setLengthFieldLength(protocolParser.getLengthFieldLength());
        respVO.setByteOrder(protocolParser.getByteOrder());
        respVO.setFieldSchema(convertJsonToMap(protocolParser.getFieldSchema()));
        respVO.setCommandMapping(convertJsonToMap(protocolParser.getCommandMapping()));
        respVO.setIsActive(protocolParser.getIsActive() != null && protocolParser.getIsActive() == 1);
        respVO.setFixedDataLength(protocolParser.getFixedDataLength());
        respVO.setDelimiter(protocolParser.getDelimiter());
        respVO.setJsonCommandField(protocolParser.getJsonCommandField());
        respVO.setJsonDataField(protocolParser.getJsonDataField());
        respVO.setCustomParserClass(protocolParser.getCustomParserClass());
        respVO.setCustomConfig(protocolParser.getCustomConfig());
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得协议解析器配置表 - 支持动态协议解析分页")
    @PreAuthorize("@ss.hasPermission('iot:protocol-parser:query')")
    public CommonResult<PageResult<ProtocolParserRespVO>> getProtocolParserPage(@Valid ProtocolParserPageReqVO pageReqVO) {
        PageResult<ProtocolParserDO> pageResult = protocolParserService.getProtocolParserPage(pageReqVO);
        List<ProtocolParserDO> doList = pageResult.getList();
        List<ProtocolParserRespVO> list = new java.util.ArrayList<>();
        for (ProtocolParserDO protocolParser : doList) {
            ProtocolParserRespVO respVO = new ProtocolParserRespVO();
            respVO.setId(protocolParser.getId());
            respVO.setCreateTime(protocolParser.getCreateTime());
            respVO.setParserCode(protocolParser.getParserCode());
            respVO.setParserName(protocolParser.getParserName());
            respVO.setDescription(protocolParser.getDescription());
            respVO.setFrameDetection(protocolParser.getFrameDetection());
            respVO.setHeaderHex(protocolParser.getHeaderHex());
            respVO.setHeaderLength(protocolParser.getHeaderLength());
            respVO.setTrailerHex(protocolParser.getTrailerHex());
            respVO.setLengthFieldOffset(protocolParser.getLengthFieldOffset());
            respVO.setLengthFieldLength(protocolParser.getLengthFieldLength());
            respVO.setByteOrder(protocolParser.getByteOrder());
            respVO.setFieldSchema(convertJsonToMap(protocolParser.getFieldSchema()));
            respVO.setCommandMapping(convertJsonToMap(protocolParser.getCommandMapping()));
            respVO.setIsActive(protocolParser.getIsActive() != null && protocolParser.getIsActive() == 1);
            respVO.setFixedDataLength(protocolParser.getFixedDataLength());
            respVO.setDelimiter(protocolParser.getDelimiter());
            respVO.setJsonCommandField(protocolParser.getJsonCommandField());
            respVO.setJsonDataField(protocolParser.getJsonDataField());
            respVO.setCustomParserClass(protocolParser.getCustomParserClass());
            respVO.setCustomConfig(protocolParser.getCustomConfig());
            list.add(respVO);
        }
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/list")
    @Operation(summary = "获得所有启用的协议解析器配置表")
    @PreAuthorize("@ss.hasPermission('iot:protocol-parser:query')")
    public CommonResult<List<ProtocolParserRespVO>> getEnabledProtocolParsers() {
        List<ProtocolParserDO> doList = protocolParserService.getEnabledProtocolParsers();
        List<ProtocolParserRespVO> list = new java.util.ArrayList<>();
        for (ProtocolParserDO protocolParser : doList) {
            ProtocolParserRespVO respVO = new ProtocolParserRespVO();
            respVO.setId(protocolParser.getId());
            respVO.setParserCode(protocolParser.getParserCode());
            respVO.setParserName(protocolParser.getParserName());
            respVO.setDescription(protocolParser.getDescription());
            respVO.setFrameDetection(protocolParser.getFrameDetection());
            respVO.setHeaderHex(protocolParser.getHeaderHex());
            respVO.setHeaderLength(protocolParser.getHeaderLength());
            respVO.setTrailerHex(protocolParser.getTrailerHex());
            respVO.setLengthFieldOffset(protocolParser.getLengthFieldOffset());
            respVO.setLengthFieldLength(protocolParser.getLengthFieldLength());
            respVO.setByteOrder(protocolParser.getByteOrder());
            respVO.setFieldSchema(convertJsonToMap(protocolParser.getFieldSchema()));
            respVO.setCommandMapping(convertJsonToMap(protocolParser.getCommandMapping()));
            respVO.setIsActive(protocolParser.getIsActive() != null && protocolParser.getIsActive() == 1);
            respVO.setFixedDataLength(protocolParser.getFixedDataLength());
            respVO.setDelimiter(protocolParser.getDelimiter());
            respVO.setJsonCommandField(protocolParser.getJsonCommandField());
            respVO.setJsonDataField(protocolParser.getJsonDataField());
            respVO.setCustomParserClass(protocolParser.getCustomParserClass());
            respVO.setCustomConfig(protocolParser.getCustomConfig());
            list.add(respVO);
        }
        return success(list);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出协议解析器配置表 - 支持动态协议解析 Excel")
    @PreAuthorize("@ss.hasPermission('iot:protocol-parser:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProtocolParserExcel(@Valid ProtocolParserPageReqVO pageReqVO,
                                         HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProtocolParserDO> list = protocolParserService.getProtocolParserPage(pageReqVO).getList();
        ExcelUtils.write(response, "协议解析器配置表 - 支持动态协议解析.xls", "数据", ProtocolParserRespVO.class,
                BeanUtils.toBean(list, ProtocolParserRespVO.class));
    }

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
}
