package cn.iocoder.dfy.module.iot.service.protocolparser;

import javax.validation.*;
import cn.iocoder.dfy.module.iot.controller.admin.protocolparser.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolparser.ProtocolParserDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import java.util.List;

/**
 * 协议解析器配置表 - 支持动态协议解析 Service 接口
 *
 * @author dfy
 */
public interface ProtocolParserService {

    /**
     * 创建协议解析器配置表 - 支持动态协议解析
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProtocolParser(@Valid ProtocolParserSaveReqVO createReqVO);

    /**
     * 更新协议解析器配置表 - 支持动态协议解析
     *
     * @param updateReqVO 更新信息
     */
    void updateProtocolParser(@Valid ProtocolParserSaveReqVO updateReqVO);

    /**
     * 删除协议解析器配置表 - 支持动态协议解析
     *
     * @param id 编号
     */
    void deleteProtocolParser(Long id);

    /**
     * 获得协议解析器配置表 - 支持动态协议解析
     *
     * @param id 编号
     * @return 协议解析器配置表 - 支持动态协议解析
     */
    ProtocolParserDO getProtocolParser(Long id);

    /**
     * 根据解析器编码获得协议解析器配置表
     *
     * @param parserCode 解析器编码
     * @return 协议解析器配置表 - 支持动态协议解析
     */
    ProtocolParserDO getProtocolParserByParserCode(String parserCode);

    /**
     * 获得协议解析器配置表 - 支持动态协议解析分页
     *
     * @param pageReqVO 分页查询
     * @return 协议解析器配置表 - 支持动态协议解析分页
     */
    PageResult<ProtocolParserDO> getProtocolParserPage(ProtocolParserPageReqVO pageReqVO);

    /**
     * 获得所有启用的协议解析器配置表
     *
     * @return 协议解析器配置表列表
     */
    List<ProtocolParserDO> getEnabledProtocolParsers();

}