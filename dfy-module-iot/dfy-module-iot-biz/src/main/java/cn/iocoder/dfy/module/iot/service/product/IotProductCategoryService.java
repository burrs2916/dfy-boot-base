package cn.iocoder.dfy.module.iot.service.product;

import java.util.*;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.category.IotProductCategoryPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.category.IotProductCategoryReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.category.IotProductCategorySaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductCategoryDO;

import javax.validation.Valid;

import static cn.iocoder.dfy.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * 产品分类 Service 接口
 *
 * @author dfy
 */
public interface IotProductCategoryService {

    /**
     * 创建产品分类
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProductCategory(@Valid IotProductCategorySaveReqVO createReqVO);

    /**
     * 更新产品分类
     *
     * @param updateReqVO 更新信息
     */
    void updateProductCategory(@Valid IotProductCategorySaveReqVO updateReqVO);

    /**
     * 删除产品分类
     *
     * @param id 编号
     */
    void deleteProductCategory(Long id);

    /**
     * 获得产品分类
     *
     * @param id 编号
     * @return 产品分类
     */
    IotProductCategoryDO getProductCategory(Long id);

    /**
     * 获得产品分类分页
     *
     * @param pageReqVO 分页查询
     * @return 产品分类分页
     */
    PageResult<IotProductCategoryDO> getProductCategoryPage(IotProductCategoryPageReqVO pageReqVO);

    /**
     * 获得各个品类下设备数量统计，其中 key 是产品分类名
     *
     * @return 品类设备统计列表
     */
    List<IotProductCategoryDO> getProductCategoryListByStatus(Integer status);

    /**
     * 获得产品分类 Map
     *
     * @param ids 编号
     * @return 产品分类 Map
     */
    default Map<Long, IotProductCategoryDO> getProductCategoryMap(Collection<Long> ids) {
        return convertMap(getProductCategoryList(ids), IotProductCategoryDO::getId);
    }

    /**
     * 获得产品分类列表
     *
     * @param ids 编号
     * @return 产品分类列表
     */
    List<IotProductCategoryDO> getProductCategoryList(Collection<Long> ids);


    /**
     * 获取所有产品分类列表
     *
     * @param reqVO 产品分类请求对象，包含查询条件
     * @return 返回产品分类列表，包含所有符合条件的分类信息
     */
    List<IotProductCategoryDO> getProductCategoryAllList(@Valid IotProductCategoryReqVO reqVO);



    /**
     * 删除产品分类
     *
     * @return
     * @param ids
     */
    void deleteBatchProductCategory(Collection<Long> ids);
}