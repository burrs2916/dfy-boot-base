package cn.iocoder.dfy.module.iot.service.protocolparser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import cn.iocoder.dfy.module.iot.controller.admin.protocolparser.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolparser.ProtocolParserDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.module.iot.dal.mysql.protocolparser.ProtocolParserMapper;
import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants.*;

import java.util.List;
import java.util.Map;

/**
 * 协议解析器配置表 - 支持动态协议解析 Service 实现类
 *
 * @author dfy
 */
@Service
@Validated
public class ProtocolParserServiceImpl implements ProtocolParserService {

    @Resource
    private ProtocolParserMapper protocolParserMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public Long createProtocolParser(ProtocolParserSaveReqVO createReqVO) {
        // 插入
        ProtocolParserDO protocolParser = BeanUtils.toBean(createReqVO, ProtocolParserDO.class);
        // 将Map转换为JSON字符串
        protocolParser.setFieldSchema(convertMapToJson(createReqVO.getFieldSchema()));
        protocolParser.setCommandMapping(convertMapToJson(createReqVO.getCommandMapping()));
        // 将Boolean转换为Integer
        protocolParser.setIsActive(createReqVO.getIsActive() != null && createReqVO.getIsActive() ? 1 : 0);
        protocolParserMapper.insert(protocolParser);
        // 返回
        return protocolParser.getId();
    }

    @Override
    public void updateProtocolParser(ProtocolParserSaveReqVO updateReqVO) {
        // 校验存在
        validateProtocolParserExists(updateReqVO.getId());
        // 更新
        ProtocolParserDO updateObj = BeanUtils.toBean(updateReqVO, ProtocolParserDO.class);
        // 将Map转换为JSON字符串
        updateObj.setFieldSchema(convertMapToJson(updateReqVO.getFieldSchema()));
        updateObj.setCommandMapping(convertMapToJson(updateReqVO.getCommandMapping()));
        // 将Boolean转换为Integer
        updateObj.setIsActive(updateReqVO.getIsActive() != null && updateReqVO.getIsActive() ? 1 : 0);
        protocolParserMapper.updateById(updateObj);
    }

    @Override
    public void deleteProtocolParser(Long id) {
        // 校验存在
        validateProtocolParserExists(id);
        // 删除
        protocolParserMapper.deleteById(id);
    }

    private void validateProtocolParserExists(Long id) {
        if (protocolParserMapper.selectById(id) == null) {
            throw exception(PROTOCOL_PARSER_NOT_EXISTS);
        }
    }

    @Override
    public ProtocolParserDO getProtocolParser(Long id) {
        return protocolParserMapper.selectById(id);
    }

    @Override
    public ProtocolParserDO getProtocolParserByParserCode(String parserCode) {
        return protocolParserMapper.selectOne(new LambdaQueryWrapperX<ProtocolParserDO>()
                .eq(ProtocolParserDO::getParserCode, parserCode));
    }

    @Override
    public PageResult<ProtocolParserDO> getProtocolParserPage(ProtocolParserPageReqVO pageReqVO) {
        return protocolParserMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ProtocolParserDO> getEnabledProtocolParsers() {
        return protocolParserMapper.selectEnabledParsers();
    }

    /**
     * 将Map转换为JSON字符串
     */
    private String convertMapToJson(Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON转换失败", e);
        }
    }

}