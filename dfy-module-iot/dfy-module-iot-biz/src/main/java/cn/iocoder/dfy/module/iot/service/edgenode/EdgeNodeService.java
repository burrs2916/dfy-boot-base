package cn.iocoder.dfy.module.iot.service.edgenode;

import javax.validation.*;
import java.util.List;
import cn.iocoder.dfy.module.iot.controller.admin.edgenode.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.edgenode.EdgeNodeDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;

/**
 * 节点信息 Service 接口
 *
 * @author dfy
 */
public interface EdgeNodeService {

    /**
     * 创建节点信息
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createEdgeNode(@Valid EdgeNodeSaveReqVO createReqVO);

    /**
     * 更新节点信息
     *
     * @param updateReqVO 更新信息
     */
    void updateEdgeNode(@Valid EdgeNodeSaveReqVO updateReqVO);

    /**
     * 删除节点信息
     *
     * @param id 编号
     */
    void deleteEdgeNode(Long id);

    /**
     * 获得节点信息
     *
     * @param id 编号
     * @return 节点信息
     */
    EdgeNodeDO getEdgeNode(Long id);

    /**
     * 获得节点信息分页
     *
     * @param pageReqVO 分页查询
     * @return 节点信息分页
     */
    PageResult<EdgeNodeDO> getEdgeNodePage(EdgeNodePageReqVO pageReqVO);

    /**
     * 根据 nodeId 获取节点信息
     *
     * @param nodeId 节点ID
     * @return 节点信息
     */
    EdgeNodeDO getEdgeNodeByNodeId(String nodeId);

    /**
     * 更新或创建节点状态
     *
     * @param nodeId   节点ID
     * @param online   在线状态
     * @param timestamp 时间戳
     * @param userId   用户ID
     */
    void updateOrCreateNodeStatus(String nodeId, Boolean online, Long timestamp, String userId);

    /**
     * 获取节点列表（下拉选择用）
     *
     * @return 节点列表
     */
    List<EdgeNodeDO> getEdgeNodeList();

}