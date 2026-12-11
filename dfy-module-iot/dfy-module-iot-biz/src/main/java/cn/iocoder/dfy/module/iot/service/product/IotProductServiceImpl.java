package cn.iocoder.dfy.module.iot.service.product;

import cn.iocoder.dfy.module.iot.controller.admin.product.vo.product.IotProductPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.product.IotProductSaveReqVO;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.module.iot.dal.mysql.product.IotProductMapper;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants.*;

/**
 * IoT 产品 Service 实现类
 *
 * @author dfy
 */
@Service
@Validated
public class IotProductServiceImpl implements IotProductService {

    @Resource
    private IotProductMapper productMapper;

    @Override
    public Long createProduct(IotProductSaveReqVO createReqVO) {
        // 插入
        IotProductDO product = BeanUtils.toBean(createReqVO, IotProductDO.class);
        productMapper.insert(product);
        // 返回
        return product.getId();
    }

    @Override
    public void updateProduct(IotProductSaveReqVO updateReqVO) {
        // 校验存在
        validateProductExists(updateReqVO.getId());
        // 更新
        IotProductDO updateObj = BeanUtils.toBean(updateReqVO, IotProductDO.class);
        productMapper.updateById(updateObj);
    }

    @Override
    public void deleteProduct(Long id) {
        // 校验存在
        validateProductExists(id);
        // 删除
        productMapper.deleteById(id);
    }


    @Override
    public IotProductDO validateProductExists(Long id) {
        IotProductDO product = productMapper.selectById(id);
        if (product == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        return product;
    }

    @Override
    public IotProductDO getProduct(Long id) {
        return productMapper.selectById(id);
    }

    @Override
    public PageResult<IotProductDO> getProductPage(IotProductPageReqVO pageReqVO) {
        return productMapper.selectPage(pageReqVO);
    }

    @Override
    public List<IotProductDO> getProductList() {
        return productMapper.selectList();
    }

    @Override
    public void updateProductStatus(Long id, Integer status) {
        validateProductExists(id);
        IotProductDO updateObj = IotProductDO.builder().id(id).status(status).build();
        productMapper.updateById(updateObj);
    }

    @Override
    public IotProductDO getProductByCode(Integer productCode) {
        return productMapper.selectOne(IotProductDO::getProductCode, productCode);
    }

    @Override
    public Map<Long, Long> getCategoryProductCounts() {
        List<IotProductDO> products = productMapper.selectList();
        return products.stream()
                .collect(Collectors.groupingBy(IotProductDO::getCategoryId, Collectors.counting()));
    }

}