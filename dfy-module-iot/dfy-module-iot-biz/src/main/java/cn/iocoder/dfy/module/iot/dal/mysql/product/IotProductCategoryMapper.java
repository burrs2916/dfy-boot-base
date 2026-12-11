package cn.iocoder.dfy.module.iot.dal.mysql.product;

import java.util.*;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.category.IotProductCategoryPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.category.IotProductCategoryReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductCategoryDO;
import cn.iocoder.dfy.module.iot.dal.dataobject.thingmodel.IotThingModelDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 产品分类 Mapper
 *
 * @author dfy
 */
@Mapper
public interface IotProductCategoryMapper extends BaseMapperX<IotProductCategoryDO> {

    default PageResult<IotProductCategoryDO> selectPage(IotProductCategoryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IotProductCategoryDO>()
                .likeIfPresent(IotProductCategoryDO::getName, reqVO.getName())
                .eqIfPresent(IotProductCategoryDO::getParentId, reqVO.getParentId())
                .eqIfPresent(IotProductCategoryDO::getHasChild, reqVO.getHasChild())
                .eqIfPresent(IotProductCategoryDO::getSort, reqVO.getSort())
                .eqIfPresent(IotProductCategoryDO::getStatus, reqVO.getStatus())
                .eqIfPresent(IotProductCategoryDO::getDescription, reqVO.getDescription())
                .betweenIfPresent(IotProductCategoryDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(IotProductCategoryDO::getId));
    }

    default List<IotProductCategoryDO> selectListByStatus(Integer status) {
        return selectList(IotProductCategoryDO::getStatus, status);
    }


    default List<IotProductCategoryDO> selectList(IotProductCategoryReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<IotProductCategoryDO>()
                .likeIfPresent(IotProductCategoryDO::getName, reqVO.getName())
                .eqIfPresent(IotProductCategoryDO::getParentId, reqVO.getParentId())
                .eqIfPresent(IotProductCategoryDO::getHasChild, reqVO.getHasChild())
                .eqIfPresent(IotProductCategoryDO::getSort, reqVO.getSort())
                .eqIfPresent(IotProductCategoryDO::getStatus, reqVO.getStatus())
                .eqIfPresent(IotProductCategoryDO::getDescription, reqVO.getDescription())
                .betweenIfPresent(IotProductCategoryDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(IotProductCategoryDO::getId));
    }
}