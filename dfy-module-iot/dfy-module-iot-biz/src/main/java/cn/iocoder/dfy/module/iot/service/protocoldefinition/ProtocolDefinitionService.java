package cn.iocoder.dfy.module.iot.service.protocoldefinition;

import java.util.*;
import javax.validation.*;
import cn.iocoder.dfy.module.iot.controller.admin.protocoldefinition.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocoldefinition.ProtocolDefinitionDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;

/**
 * 协议定义 Service 接口
 *
 * @author dfy
 */
public interface ProtocolDefinitionService {

    /**
     * 创建协议定义
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProtocolDefinition(@Valid ProtocolDefinitionSaveReqVO createReqVO);

    /**
     * 更新协议定义
     *
     * @param updateReqVO 更新信息
     */
    void updateProtocolDefinition(@Valid ProtocolDefinitionSaveReqVO updateReqVO);

    /**
     * 删除协议定义
     *
     * @param id 编号
     */
    void deleteProtocolDefinition(Long id);

    /**
     * 获得协议定义
     *
     * @param id 编号
     * @return 协议定义
     */
    ProtocolDefinitionDO getProtocolDefinition(Long id);

    /**
     * 获得协议定义分页
     *
     * @param pageReqVO 分页查询
     * @return 协议定义分页
     */
    PageResult<ProtocolDefinitionDO> getProtocolDefinitionPage(ProtocolDefinitionPageReqVO pageReqVO);


    /**
     * 根据协议编码获得协议定义
     *
     * @param protocolCode 协议编码
     * @return 协议定义
     */
    ProtocolDefinitionDO getProtocolDefinitionByProtocolCode(String protocolCode);
}