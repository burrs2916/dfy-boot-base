package cn.iocoder.dfy.module.iot.dal.mysql.protocolparser;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolparser.ProtocolParserDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.dfy.module.iot.controller.admin.protocolparser.vo.*;
import java.util.List;

/**
 * 协议解析器配置表 - 支持动态协议解析 Mapper
 *
 * @author dfy
 */
@Mapper
public interface ProtocolParserMapper extends BaseMapperX<ProtocolParserDO> {

    default PageResult<ProtocolParserDO> selectPage(ProtocolParserPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProtocolParserDO>()
                .betweenIfPresent(ProtocolParserDO::getCreateTime, reqVO.getCreateTime())
                .eqIfPresent(ProtocolParserDO::getParserCode, reqVO.getParserCode())
                .likeIfPresent(ProtocolParserDO::getParserName, reqVO.getParserName())
                .eqIfPresent(ProtocolParserDO::getDescription, reqVO.getDescription())
                .eqIfPresent(ProtocolParserDO::getFrameDetection, reqVO.getFrameDetection())
                .eqIfPresent(ProtocolParserDO::getHeaderHex, reqVO.getHeaderHex())
                .eqIfPresent(ProtocolParserDO::getHeaderLength, reqVO.getHeaderLength())
                .eqIfPresent(ProtocolParserDO::getTrailerHex, reqVO.getTrailerHex())
                .eqIfPresent(ProtocolParserDO::getLengthFieldOffset, reqVO.getLengthFieldOffset())
                .eqIfPresent(ProtocolParserDO::getLengthFieldLength, reqVO.getLengthFieldLength())
                .eqIfPresent(ProtocolParserDO::getByteOrder, reqVO.getByteOrder())
                .eqIfPresent(ProtocolParserDO::getFieldSchema, reqVO.getFieldSchema())
                .eqIfPresent(ProtocolParserDO::getCommandMapping, reqVO.getCommandMapping())
                .eqIfPresent(ProtocolParserDO::getIsActive, reqVO.getIsActive())
                .eqIfPresent(ProtocolParserDO::getFixedDataLength, reqVO.getFixedDataLength())
                .eqIfPresent(ProtocolParserDO::getDelimiter, reqVO.getDelimiter())
                .eqIfPresent(ProtocolParserDO::getJsonCommandField, reqVO.getJsonCommandField())
                .eqIfPresent(ProtocolParserDO::getJsonDataField, reqVO.getJsonDataField())
                .eqIfPresent(ProtocolParserDO::getCustomParserClass, reqVO.getCustomParserClass())
                .eqIfPresent(ProtocolParserDO::getCustomConfig, reqVO.getCustomConfig())
                .orderByDesc(ProtocolParserDO::getId));
    }

    default List<ProtocolParserDO> selectEnabledParsers() {
        return selectList(new LambdaQueryWrapperX<ProtocolParserDO>()
                .eq(ProtocolParserDO::getIsActive, 1)
                .orderByAsc(ProtocolParserDO::getParserName));
    }

}