package cn.iocoder.dfy.module.iot.convert.protocol;

import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolcategory.ProtocolCategoryDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocoldefinition.ProtocolDefinitionDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance.ProtocolInstanceKtDO;
import cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo.ProtocolInstanceExtRespVO;
import cn.iocoder.dfy.module.iot.service.protocolinstance.ProtocolInstanceService;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolparser.ProtocolParserDO;
import cn.iocoder.dfy.module.iot.controller.admin.protocolparser.vo.ProtocolParserRespVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.NoSuchElementException;

@Mapper
public interface ProtocolConvert {

    ProtocolConvert INSTANCE = Mappers.getMapper(ProtocolConvert.class);

    /**
     * 根据 instanceCode 从 Service 获取 ProtocolInstanceDO，包含入参校验与空校验。
     *
     * @param instanceCode 实例编码，不能为空
     * @param protocolInstanceService 必须提供，用于查询
     * @return 非空的 ProtocolInstanceDO
     * @throws IllegalArgumentException 参数错误
     * @throws NoSuchElementException 找不到对应实例
     */
    default ProtocolInstanceKtDO getInstanceByInstanceCode(String instanceCode,
                                                         ProtocolInstanceService protocolInstanceService) {
        if (protocolInstanceService == null) {
            throw new IllegalArgumentException("protocolInstanceService 不能为空");
        }
        if (instanceCode == null || instanceCode.trim().isEmpty()) {
            throw new IllegalArgumentException("instanceCode 不能为空");
        }
        ProtocolInstanceKtDO protocolInstance = protocolInstanceService.getProtocolInstanceByInstanceCode(instanceCode);
        if (protocolInstance == null) {
            throw new NoSuchElementException("未找到协议运行实例，instanceCode=" + instanceCode);
        }
        return protocolInstance;
    }

    /**
     * 将 ProtocolInstanceDO + ProtocolDefinitionDO + ProtocolCategoryDO 合并映射为 ProtocolInstanceExtRespVO。
     * 先将实例对象的字段映射为 VO（基础字段），再有选择地将 definition/category 的字段合并到 VO，优先保留 definition/category 中更语义明确的字段。
     *
     * 返回 null 当 protocolInstance 为空。
     */
    default ProtocolInstanceExtRespVO convert(ProtocolInstanceKtDO protocolInstance,
                                              ProtocolDefinitionDO protocolDefinition,
                                              ProtocolCategoryDO protocolCategory,
                                              ProtocolParserDO protocolParser) {
        if (protocolInstance == null) {
            return null;
        }
        // 先把实例基础字段映射过去
        ProtocolInstanceExtRespVO vo = BeanUtils.toBean(protocolInstance, ProtocolInstanceExtRespVO.class);

        // 合并协议定义的相关字段（若存在），避免覆盖实例本身的必要字段
        if (protocolDefinition != null) {
            // 仅拷贝协议定义中常见且语义明确的字段到 VO，避免无意识覆盖
            // 使用 BeanUtils.copyProperties 会覆盖同名字段；按照项目习惯优先拷贝定义的名称/编码/描述类字段
            if (protocolDefinition.getCode() != null) {
                vo.setProtocolCode(protocolDefinition.getCode());
            }
            if (protocolDefinition.getName() != null) {
                vo.setProtocolName(protocolDefinition.getName());
            }
            if (protocolDefinition.getCategoryCode() != null) {
                vo.setCategoryCode(protocolDefinition.getCategoryCode());
            }
            if (protocolDefinition.getTransportType() != null) {
                vo.setTransportType(protocolDefinition.getTransportType());
            }
            if (protocolDefinition.getDefaultConfig() != null) {
                vo.setDefaultConfig(protocolDefinition.getDefaultConfig());
            }
            if (protocolDefinition.getConfigurable() != null) {
                vo.setConfigurable(protocolDefinition.getConfigurable());
            }
        }

        // 合并协议分类的相关字段（若存在）
        if (protocolCategory != null) {
            if (protocolCategory.getCode() != null) {
                vo.setCategoryCode(protocolCategory.getCode());
            }
            if (protocolCategory.getName() != null) {
                vo.setCategoryName(protocolCategory.getName());
            }
        }

        // 合并协议解析器的相关字段（若存在）
        if (protocolParser != null) {
            ProtocolParserRespVO parserVO = new ProtocolParserRespVO();
            parserVO.setId(protocolParser.getId());
            parserVO.setParserCode(protocolParser.getParserCode());
            parserVO.setParserName(protocolParser.getParserName());
            parserVO.setDescription(protocolParser.getDescription());
            parserVO.setFrameDetection(protocolParser.getFrameDetection());
            parserVO.setHeaderHex(protocolParser.getHeaderHex());
            parserVO.setHeaderLength(protocolParser.getHeaderLength());
            parserVO.setTrailerHex(protocolParser.getTrailerHex());
            parserVO.setLengthFieldOffset(protocolParser.getLengthFieldOffset());
            parserVO.setLengthFieldLength(protocolParser.getLengthFieldLength());
            parserVO.setByteOrder(protocolParser.getByteOrder());
            parserVO.setFieldSchema(null);
            parserVO.setCommandMapping(null);
            parserVO.setIsActive(protocolParser.getIsActive() != null && protocolParser.getIsActive() == 1);
            parserVO.setFixedDataLength(protocolParser.getFixedDataLength());
            parserVO.setDelimiter(protocolParser.getDelimiter());
            parserVO.setJsonCommandField(protocolParser.getJsonCommandField());
            parserVO.setJsonDataField(protocolParser.getJsonDataField());
            parserVO.setCustomParserClass(protocolParser.getCustomParserClass());
            parserVO.setCustomConfig(protocolParser.getCustomConfig());
            vo.setParser(parserVO);
        }

        return vo;
    }
}