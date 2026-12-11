package cn.iocoder.dfy.module.iot.service.protocolcategory;

import java.util.*;
import javax.validation.*;
import cn.iocoder.dfy.module.iot.controller.admin.protocolcategory.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolcategory.ProtocolCategoryDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;

/**
 * 协议分类 Service 接口
 *
 * @author dfy
 */
public interface ProtocolCategoryService {

    /**
     * 创建协议分类
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProtocolCategory(@Valid ProtocolCategorySaveReqVO createReqVO);

    /**
     * 更新协议分类
     *
     * @param updateReqVO 更新信息
     */
    void updateProtocolCategory(@Valid ProtocolCategorySaveReqVO updateReqVO);

    /**
     * 删除协议分类
     *
     * @param id 编号
     */
    void deleteProtocolCategory(Long id);

    /**
     * 获得协议分类
     *
     * @param id 编号
     * @return 协议分类
     */
    ProtocolCategoryDO getProtocolCategory(Long id);

    /**
     * 获得协议分类分页
     *
     * @param pageReqVO 分页查询
     * @return 协议分类分页
     */
    PageResult<ProtocolCategoryDO> getProtocolCategoryPage(ProtocolCategoryPageReqVO pageReqVO);

    /**
     * 通过 categoryCode 获得协议分类
     *
     * @param categoryCode 分类编码
     * @return ProtocolCategoryDO 或 null
     */
    ProtocolCategoryDO getProtocolCategoryByCategoryCode(String categoryCode);
}