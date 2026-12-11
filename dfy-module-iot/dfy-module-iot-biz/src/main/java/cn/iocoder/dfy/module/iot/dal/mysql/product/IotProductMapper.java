package cn.iocoder.dfy.module.iot.dal.mysql.product;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.product.IotProductPageReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * IoT 产品 Mapper
 *
 * @author dfy
 */
@Mapper
public interface IotProductMapper extends BaseMapperX<IotProductDO> {

    default PageResult<IotProductDO> selectPage(IotProductPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IotProductDO>()
                .likeIfPresent(IotProductDO::getName, reqVO.getName())
                .likeIfPresent(IotProductDO::getCompanyName, reqVO.getCompanyName())
                .eqIfPresent(IotProductDO::getProductKey, reqVO.getProductKey())
                .eqIfPresent(IotProductDO::getProductCode, reqVO.getProductCode())
                .eqIfPresent(IotProductDO::getCategoryId, reqVO.getCategoryId())
                .inIfPresent(IotProductDO::getCategoryId, reqVO.getCategoryIds())
                .eqIfPresent(IotProductDO::getIcon, reqVO.getIcon())
                .eqIfPresent(IotProductDO::getPicUrl, reqVO.getPicUrl())
                .eqIfPresent(IotProductDO::getDescription, reqVO.getDescription())
                .eqIfPresent(IotProductDO::getStatus, reqVO.getStatus())
                .eqIfPresent(IotProductDO::getDeviceType, reqVO.getDeviceType())
                .eqIfPresent(IotProductDO::getProtocolType, reqVO.getProtocolType())
                .eqIfPresent(IotProductDO::getInstanceCode, reqVO.getInstanceCode())
                .eqIfPresent(IotProductDO::getProductTags, reqVO.getProductTags())
                .betweenIfPresent(IotProductDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(IotProductDO::getId));
    }

}