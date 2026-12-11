package cn.iocoder.dfy.module.iot.service.product;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.dfy.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.category.IotProductCategoryPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.category.IotProductCategoryReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.category.IotProductCategorySaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductCategoryDO;
import cn.iocoder.dfy.module.iot.dal.mysql.product.IotProductCategoryMapper;
import cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import javax.annotation.Resource;
import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants.*;

/**
 * 产品分类 Service 实现类
 *
 * @author dfy
 */
@Service
@Validated
public class IotProductCategoryServiceImpl implements IotProductCategoryService {

    @Resource
    private IotProductCategoryMapper productCategoryMapper;

    @Resource
    private IotProductCategoryMapper iotProductCategoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProductCategory(IotProductCategorySaveReqVO createReqVO) {
        // 1. 获取父节点ID
        Long parentId = createReqVO.getParentId();

        // 2. 判断是否是主目录（parentId为0）
        if (parentId == 0L) {
            // 2.1 如果是主目录，设置当前节点的hasChild为0（表示没有子节点）
            createReqVO.setHasChild(false);
        } else {
            // 2.2 如果不是主目录，需要处理父节点的hasChild字段

            // 2.2.1 查询父节点是否存在
            IotProductCategoryDO parentCategory = productCategoryMapper.selectById(parentId);
            if (parentCategory == null) {
                throw exception(PRODUCT_CATEGORY_NOT_EXISTS);
            }

            // 2.2.2 设置当前节点的hasChild为0（新增节点默认没有子节点）
            createReqVO.setHasChild(false);

            // 2.2.3 检查父节点的hasChild字段
            if (parentCategory.getHasChild() == null || !parentCategory.getHasChild()) {
                // 如果父节点没有子节点（hasChild为0），需要更新父节点的hasChild为1
                parentCategory.setHasChild(true);
                productCategoryMapper.updateById(parentCategory);
            }
            // 如果父节点已经有子节点（hasChild为1），则不需要更新父节点
        }

        // 3. 插入新的产品分类
        IotProductCategoryDO productCategory = BeanUtils.toBean(createReqVO, IotProductCategoryDO.class);
        productCategoryMapper.insert(productCategory);

        // 4. 返回新增的分类ID
        return productCategory.getId();
    }

    @Override
    public void updateProductCategory(IotProductCategorySaveReqVO updateReqVO) {
        // 校验存在
        validateProductCategoryExists(updateReqVO.getId());
        // 更新
        IotProductCategoryDO updateObj = BeanUtils.toBean(updateReqVO, IotProductCategoryDO.class);
        productCategoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteProductCategory(Long id) {
        // 校验存在
        validateProductCategoryExists(id);
        // 删除
        productCategoryMapper.deleteById(id);
    }

    private void validateProductCategoryExists(Long id) {
        if (productCategoryMapper.selectById(id) == null) {
            throw exception(PRODUCT_CATEGORY_NOT_EXISTS);
        }
    }

    @Override
    public IotProductCategoryDO getProductCategory(Long id) {
        return productCategoryMapper.selectById(id);
    }

    @Override
    public PageResult<IotProductCategoryDO> getProductCategoryPage(IotProductCategoryPageReqVO pageReqVO) {
        return productCategoryMapper.selectPage(pageReqVO);
    }

    @Override
    public List<IotProductCategoryDO> getProductCategoryListByStatus(Integer status) {
        return productCategoryMapper.selectListByStatus(status);
    }

    @Override
    public List<IotProductCategoryDO> getProductCategoryList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return CollUtil.newArrayList();
        }
        return iotProductCategoryMapper.selectByIds(ids);
    }

    @Override
    public List<IotProductCategoryDO> getProductCategoryAllList(IotProductCategoryReqVO reqVO) {

        return iotProductCategoryMapper.selectList(reqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatchProductCategory(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }

        // 1. 查询要删除的分类及其所有子孙节点
        Set<Long> allCategoryIds = new HashSet<>();
        for (Long id : ids) {
            // 添加当前节点
            allCategoryIds.add(id);
            // 递归查找所有子节点
            addChildCategoryIds(allCategoryIds, id);
        }

        // 2. 查询所有相关分类数据
        List<IotProductCategoryDO> allCategories = iotProductCategoryMapper.selectByIds(allCategoryIds);

        // 3. 判断传入的ID数量是否与查询到的数据一致
        if (allCategoryIds.size() > ids.size()) {
            // 说明传入的数据不完整，存在未包含的子节点
            throw exception(ErrorCodeConstants.PRODUCT_CATEGORY_DELETE_WITH_CHILDREN);
        }

        // 4. 在删除前，先获取父节点ID集合，用于后续更新hasChild字段
        Set<Long> parentIds = new HashSet<>();
        for (IotProductCategoryDO category : allCategories) {
            Long parentId = category.getParentId();
            if (parentId != 0L) { // 过滤掉根节点
                parentIds.add(parentId);
            }
        }

        // 5. 执行删除操作
        iotProductCategoryMapper.deleteByIds(ids);

        // 6. 更新父节点的hasChild字段
        updateParentHasChildField(parentIds);
    }

    /**
     * 更新父节点的hasChild字段
     * @param parentIds 被删除节点的父节点ID集合
     */
    private void updateParentHasChildField(Collection<Long> parentIds) {
        if (CollUtil.isEmpty(parentIds)) {
            return;
        }

        // 过滤掉0（根节点）
        parentIds.remove(0L);
        if (CollUtil.isEmpty(parentIds)) {
            return;
        }

        // 检查每个父节点是否还有子节点
        for (Long parentId : parentIds) {
            // 查询该父节点下的剩余子节点数量
            Long childCount = iotProductCategoryMapper.selectCount(
                    new LambdaQueryWrapperX<IotProductCategoryDO>().eq(IotProductCategoryDO::getParentId, parentId));

            // 如果没有子节点了，更新hasChild字段为0
            if (childCount == 0) {
                iotProductCategoryMapper.update(new IotProductCategoryDO().setHasChild(false),
                        new LambdaQueryWrapperX<IotProductCategoryDO>().eq(IotProductCategoryDO::getId, parentId));
            }
        }
    }

    /**
     * 递归查找所有子分类ID
     * @param result 结果集合
     * @param parentId 父分类ID
     */
    private void addChildCategoryIds(Set<Long> result, Long parentId) {
        // 查询直接子节点
        List<IotProductCategoryDO> children = iotProductCategoryMapper.selectList(
                new LambdaQueryWrapperX<IotProductCategoryDO>().eq(IotProductCategoryDO::getParentId, parentId));

        for (IotProductCategoryDO child : children) {
            // 添加子节点ID
            result.add(child.getId());
            // 递归查找子节点的子节点
            addChildCategoryIds(result, child.getId());
        }

    }

}