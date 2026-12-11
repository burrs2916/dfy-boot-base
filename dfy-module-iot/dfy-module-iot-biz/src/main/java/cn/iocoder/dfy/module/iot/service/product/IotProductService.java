package cn.iocoder.dfy.module.iot.service.product;

import java.util.*;

import cn.iocoder.dfy.module.iot.controller.admin.product.vo.product.IotProductPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.product.IotProductSaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;

import javax.validation.Valid;

/**
 * IoT 产品 Service 接口
 *
 * @author dfy
 */
public interface IotProductService {

    /**
     * 创建IoT 产品
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProduct(@Valid IotProductSaveReqVO createReqVO);

    /**
     * 更新IoT 产品
     *
     * @param updateReqVO 更新信息
     */
    void updateProduct(@Valid IotProductSaveReqVO updateReqVO);

    /**
     * 删除IoT 产品
     *
     * @param id 编号
     */
    void deleteProduct(Long id);

    /**
     * 获得IoT 产品
     *
     * @param id 编号
     * @return IoT 产品
     */
    IotProductDO getProduct(Long id);

    /**
     * 获得所有产品
     *
     * @return 产品列表
     */
    List<IotProductDO> getProductList();

    /**
     * 获得IoT 产品分页
     *
     * @param pageReqVO 分页查询
     * @return IoT 产品分页
     */
    PageResult<IotProductDO> getProductPage(IotProductPageReqVO pageReqVO);

    /**
     * 校验产品存在
     *
     * @param id 编号
     * @return 产品
     */
    IotProductDO validateProductExists(Long id);

    /**
     * 更新产品状态
     *
     * @param id 编号
     * @param status 状态
     */
    void updateProductStatus(Long id, Integer status);

    /**
     * 根据产品编码获得产品
     *
     * @param productCode 产品编码
     * @return IoT 产品
     */
    IotProductDO getProductByCode(Integer productCode);

    /**
     * 获取各分类的产品数量
     *
     * @return 分类ID -> 产品数量的映射
     */
    Map<Long, Long> getCategoryProductCounts();
}