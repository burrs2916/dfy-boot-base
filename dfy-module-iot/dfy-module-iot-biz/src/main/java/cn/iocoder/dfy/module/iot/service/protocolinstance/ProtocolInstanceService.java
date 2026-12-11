package cn.iocoder.dfy.module.iot.service.protocolinstance;

import java.util.*;
import javax.validation.*;
import cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance.ProtocolInstanceKtDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;

/**
 * 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护 Service 接口
 *
 * @author dfy
 */
public interface ProtocolInstanceService {

    /**
     * 创建协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProtocolInstance(@Valid ProtocolInstanceSaveReqVO createReqVO);

    /**
     * 更新协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护
     *
     * @param updateReqVO 更新信息
     */
    void updateProtocolInstance(@Valid ProtocolInstanceSaveReqVO updateReqVO);

    /**
     * 删除协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护
     *
     * @param id 编号
     */
    void deleteProtocolInstance(Long id);

    /**
     * 获得协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护
     *
     * @param id 编号
     * @return 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护
     */
    ProtocolInstanceKtDO getProtocolInstance(Long id);

    /**
     * 获得协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护分页
     *
     * @param pageReqVO 分页查询
     * @return 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护分页
     */
    PageResult<ProtocolInstanceKtDO> getProtocolInstancePage(ProtocolInstancePageReqVO pageReqVO);

    /**
     * 通过 instanceCode 获得协议运行实例
     *
     * @param instanceCode 实例编码
     * @return ProtocolInstanceDO 或 null
     */
    ProtocolInstanceKtDO getProtocolInstanceByInstanceCode(String instanceCode);


    /**
     * 更新协议实例心跳和运行状态
     *
     * @param heartbeatReqVO 心跳请求
     */
    void updateHeartbeat(HeartbeatReqVO heartbeatReqVO);


    /**
     * 获得协议运行实例表列表
     *
     * @param reqVO
     * @return
     */
    List<ProtocolInstanceKtDO> getProtocolInstanceList(ProtocolInstanceListReqVO reqVO);

    /**
     * 更新协议实例运行状态
     *
     * @param updateReqVO 更新请求
     */
    void updateRuntimeState(ProtocolInstanceUpdateReqKtVO updateReqVO);

    /**
     * 通过 MQTT 更新协议实例状态（通用方法，避免重复更新）
     *
     * @param instanceCode 实例编码
     * @param state 运行状态
     * @param runtimeId 运行时实例ID（可选）
     */
    void updateProtocolInstanceState(String instanceCode, String state, String runtimeId);

    /**
     * 根据节点ID获取协议实例列表
     *
     * @param nodeId 节点ID
     * @return 协议实例列表
     */
    List<ProtocolInstanceKtDO> getProtocolInstanceListByNodeId(String nodeId);

    /**
     * 根据节点ID批量更新协议实例运行状态
     *
     * @param nodeId 节点ID
     * @param runtimeState 运行状态
     * @return 更新数量
     */
    int updateProtocolInstanceStateByNodeId(String nodeId, String runtimeState);
}