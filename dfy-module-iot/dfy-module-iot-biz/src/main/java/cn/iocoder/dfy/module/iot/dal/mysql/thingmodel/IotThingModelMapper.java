package cn.iocoder.dfy.module.iot.dal.mysql.thingmodel;

import java.util.*;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.dal.dataobject.thingmodel.IotThingModelDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.dfy.module.iot.controller.admin.thingmodel.vo.*;

/**
 * 物模型功能 Mapper
 *
 * @author dfy
 */
@Mapper
public interface IotThingModelMapper extends BaseMapperX<IotThingModelDO> {

    default PageResult<IotThingModelDO> selectPage(IotThingModelPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IotThingModelDO>()
                .eqIfPresent(IotThingModelDO::getIdentifier, reqVO.getIdentifier())
                .likeIfPresent(IotThingModelDO::getName, reqVO.getName())
                .eqIfPresent(IotThingModelDO::getDescription, reqVO.getDescription())
                .eqIfPresent(IotThingModelDO::getProductId, reqVO.getProductId())
                .eqIfPresent(IotThingModelDO::getProductKey, reqVO.getProductKey())
                .eqIfPresent(IotThingModelDO::getType, reqVO.getType())
                .eqIfPresent(IotThingModelDO::getProperty, reqVO.getProperty())
                .eqIfPresent(IotThingModelDO::getEvent, reqVO.getEvent())
                .eqIfPresent(IotThingModelDO::getService, reqVO.getService())
                .betweenIfPresent(IotThingModelDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(IotThingModelDO::getId));
    }

    default List<IotThingModelDO> selectListByProductId(Long productId) {
        return selectList(IotThingModelDO::getProductId, productId);
    }


    default List<IotThingModelDO> selectListByProductKey(String productKey) {
        return selectList(IotThingModelDO::getProductKey, productKey);
    }

    default List<IotThingModelDO> selectList(IotThingModelListReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<IotThingModelDO>()
                .eqIfPresent(IotThingModelDO::getIdentifier, reqVO.getIdentifier())
                .likeIfPresent(IotThingModelDO::getName, reqVO.getName())
                .eqIfPresent(IotThingModelDO::getType, reqVO.getType())
                .eqIfPresent(IotThingModelDO::getProductId, reqVO.getProductId())
                // TODO @芋艿：看看要不要加枚举
                .notIn(IotThingModelDO::getIdentifier, "get", "set", "post")
                .orderByDesc(IotThingModelDO::getId));
    }

    default IotThingModelDO selectByProductIdAndIdentifier(Long productId, String identifier) {
        return selectOne(IotThingModelDO::getProductId, productId,
                IotThingModelDO::getIdentifier, identifier);
    }

    default IotThingModelDO selectByProductIdAndName(Long productId, String name) {
        return selectOne(IotThingModelDO::getProductId, productId,
                IotThingModelDO::getName, name);
    }


    default List<IotThingModelDO> selectListByProductIdAndType(Long productId, Integer type) {
        return selectList(IotThingModelDO::getProductId, productId,
                IotThingModelDO::getType, type);
    }

    default List<IotThingModelDO> selectListByProductIdAndIdentifiersAndTypes(Long productId,
                                                                              List<String> identifiers,
                                                                              List<Integer> types) {
        return selectList(new LambdaQueryWrapperX<IotThingModelDO>()
                .eq(IotThingModelDO::getProductId, productId)
                .in(IotThingModelDO::getIdentifier, identifiers)
                .in(IotThingModelDO::getType, types));
    }
}