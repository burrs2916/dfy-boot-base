package cn.iocoder.dfy.module.iot.dal.mysql.edgenode;

import java.util.*;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.dfy.module.iot.dal.dataobject.edgenode.EdgeNodeDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.dfy.module.iot.controller.admin.edgenode.vo.*;

/**
 * 节点信息 Mapper
 *
 * @author dfy
 */
@Mapper
public interface EdgeNodeMapper extends BaseMapperX<EdgeNodeDO> {

    default PageResult<EdgeNodeDO> selectPage(EdgeNodePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EdgeNodeDO>()
                .eqIfPresent(EdgeNodeDO::getNodeId, reqVO.getNodeId())
                .likeIfPresent(EdgeNodeDO::getNodeName, reqVO.getNodeName())
                .eqIfPresent(EdgeNodeDO::getOnline, reqVO.getOnline())
                .betweenIfPresent(EdgeNodeDO::getLastOnlineTime, reqVO.getLastOnlineTime())
                .eqIfPresent(EdgeNodeDO::getLatitude, reqVO.getLatitude())
                .betweenIfPresent(EdgeNodeDO::getLastOfflineTime, reqVO.getLastOfflineTime())
                .eqIfPresent(EdgeNodeDO::getLongitude, reqVO.getLongitude())
                .eqIfPresent(EdgeNodeDO::getAltitude, reqVO.getAltitude())
                .likeIfPresent(EdgeNodeDO::getLocationName, reqVO.getLocationName())
                .eqIfPresent(EdgeNodeDO::getAddress, reqVO.getAddress())
                .eqIfPresent(EdgeNodeDO::getRegion, reqVO.getRegion())
                .eqIfPresent(EdgeNodeDO::getDescription, reqVO.getDescription())
                .eqIfPresent(EdgeNodeDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(EdgeNodeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(EdgeNodeDO::getId));
    }
    default EdgeNodeDO selectByNodeId(String nodeId) {
        return selectOne(new LambdaQueryWrapperX<EdgeNodeDO>()
                .eq(EdgeNodeDO::getNodeId, nodeId));
    }

    default List<EdgeNodeDO> selectList() {
        return selectList(new LambdaQueryWrapperX<EdgeNodeDO>()
                .orderByDesc(EdgeNodeDO::getId));
    }

}