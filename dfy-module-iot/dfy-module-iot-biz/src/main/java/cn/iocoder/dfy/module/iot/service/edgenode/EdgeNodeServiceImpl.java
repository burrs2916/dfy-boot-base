package cn.iocoder.dfy.module.iot.service.edgenode;

import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import java.util.List;
import cn.iocoder.dfy.module.iot.controller.admin.edgenode.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.edgenode.EdgeNodeDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.module.iot.dal.mysql.edgenode.EdgeNodeMapper;
import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants.*;

/**
 * 节点信息 Service 实现类
 *
 * @author dfy
 */
@Service
@Validated
public class EdgeNodeServiceImpl implements EdgeNodeService {

    @Resource
    private EdgeNodeMapper edgeNodeMapper;

    @Override
    public Long createEdgeNode(EdgeNodeSaveReqVO createReqVO) {
        // 插入
        EdgeNodeDO edgeNode = BeanUtils.toBean(createReqVO, EdgeNodeDO.class);
        edgeNodeMapper.insert(edgeNode);
        // 返回
        return edgeNode.getId();
    }

    @Override
    public void updateEdgeNode(EdgeNodeSaveReqVO updateReqVO) {
        // 校验存在
        validateEdgeNodeExists(updateReqVO.getId());
        // 更新
        EdgeNodeDO updateObj = BeanUtils.toBean(updateReqVO, EdgeNodeDO.class);
        edgeNodeMapper.updateById(updateObj);
    }

    @Override
    public void deleteEdgeNode(Long id) {
        // 校验存在
        validateEdgeNodeExists(id);
        // 删除
        edgeNodeMapper.deleteById(id);
    }

    private void validateEdgeNodeExists(Long id) {
        if (edgeNodeMapper.selectById(id) == null) {
            throw exception(EDGE_NODE_NOT_EXISTS);
        }
    }

    @Override
    public EdgeNodeDO getEdgeNode(Long id) {
        return edgeNodeMapper.selectById(id);
    }

    @Override
    public PageResult<EdgeNodeDO> getEdgeNodePage(EdgeNodePageReqVO pageReqVO) {
        return edgeNodeMapper.selectPage(pageReqVO);
    }

    @Override
    public EdgeNodeDO getEdgeNodeByNodeId(String nodeId) {
        return edgeNodeMapper.selectByNodeId(nodeId);
    }

    @Override
    public void updateOrCreateNodeStatus(String nodeId, Boolean online, Long timestamp, String userId) {
        EdgeNodeDO existingNode = edgeNodeMapper.selectByNodeId(nodeId);
        
        if (existingNode == null) {
            EdgeNodeDO newNode = new EdgeNodeDO();
            newNode.setNodeId(nodeId);
            newNode.setOnline(online);
            if (online) {
                newNode.setLastOnlineTime(java.time.Instant.ofEpochSecond(timestamp)
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
            } else {
                newNode.setLastOfflineTime(java.time.Instant.ofEpochSecond(timestamp)
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
            }
            if (userId != null && !userId.isEmpty()) {
                newNode.setCreator(userId);
                newNode.setUpdater(userId);
            }
            edgeNodeMapper.insert(newNode);
        } else {
            existingNode.setOnline(online);
            if (online) {
                existingNode.setLastOnlineTime(java.time.Instant.ofEpochSecond(timestamp)
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
            } else {
                existingNode.setLastOfflineTime(java.time.Instant.ofEpochSecond(timestamp)
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
            }
            if (userId != null && !userId.isEmpty()) {
                existingNode.setUpdater(userId);
            }
            edgeNodeMapper.updateById(existingNode);
        }
    }

    @Override
    public List<EdgeNodeDO> getEdgeNodeList() {
        return edgeNodeMapper.selectList();
    }

}