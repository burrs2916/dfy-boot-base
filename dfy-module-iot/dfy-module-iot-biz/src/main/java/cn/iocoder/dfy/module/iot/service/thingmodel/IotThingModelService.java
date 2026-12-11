package cn.iocoder.dfy.module.iot.service.thingmodel;

import java.util.*;
import cn.iocoder.dfy.module.iot.controller.admin.thingmodel.vo.*;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.module.iot.dal.dataobject.thingmodel.IotThingModelDO;

import javax.validation.Valid;

/**
 * 物模型功能 Service 接口
 *
 * @author dfy
 */
public interface IotThingModelService {

    /**
     * 创建物模型功能
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createThingModel(@Valid IotThingModelSaveReqVO createReqVO);

    /**
     * 更新物模型功能
     *
     * @param updateReqVO 更新信息
     */
    void updateThingModel(@Valid IotThingModelSaveReqVO updateReqVO);

    /**
     * 删除物模型功能
     *
     * @param id 编号
     */
    void deleteThingModel(Long id);

    /**
     * 获得物模型功能
     *
     * @param id 编号
     * @return 物模型功能
     */
    IotThingModelDO getThingModel(Long id);

    /**
     * 获得物模型功能分页
     *
     * @param pageReqVO 分页查询
     * @return 物模型功能分页
     */
    PageResult<IotThingModelDO> getThingModelPage(IotThingModelPageReqVO pageReqVO);

    /**
     * 获得产品物模型列表
     *
     * @param productId 产品编号
     * @return 产品物模型列表
     */
    List<IotThingModelDO> getThingModelListByProductId(Long productId);

    /**
     * 获得产品物模型列表
     *
     * @param reqVO 列表查询
     * @return 产品物模型列表
     */
    List<IotThingModelDO> getThingModelList(IotThingModelListReqVO reqVO);
}