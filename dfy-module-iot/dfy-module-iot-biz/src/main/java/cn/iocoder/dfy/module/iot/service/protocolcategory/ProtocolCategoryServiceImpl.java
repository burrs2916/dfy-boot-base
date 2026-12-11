package cn.iocoder.dfy.module.iot.service.protocolcategory;

import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.dfy.module.iot.controller.admin.protocolcategory.vo.*;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocolcategory.ProtocolCategoryDO;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;

import cn.iocoder.dfy.module.iot.dal.mysql.protocolcategory.ProtocolCategoryMapper;

import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants.*;

/**
 * 协议分类 Service 实现类
 *
 * @author dfy
 */
@Service
@Validated
public class ProtocolCategoryServiceImpl implements ProtocolCategoryService {

    @Resource
    private ProtocolCategoryMapper protocolCategoryMapper;

    @Override
    public Long createProtocolCategory(ProtocolCategorySaveReqVO createReqVO) {
        // 插入
        ProtocolCategoryDO protocolCategory = BeanUtils.toBean(createReqVO, ProtocolCategoryDO.class);
        protocolCategoryMapper.insert(protocolCategory);
        // 返回
        return protocolCategory.getId();
    }

    @Override
    public void updateProtocolCategory(ProtocolCategorySaveReqVO updateReqVO) {
        // 校验存在
        validateProtocolCategoryExists(updateReqVO.getId());
        // 更新
        ProtocolCategoryDO updateObj = BeanUtils.toBean(updateReqVO, ProtocolCategoryDO.class);
        protocolCategoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteProtocolCategory(Long id) {
        // 校验存在
        validateProtocolCategoryExists(id);
        // 删除
        protocolCategoryMapper.deleteById(id);
    }

    private void validateProtocolCategoryExists(Long id) {
        if (protocolCategoryMapper.selectById(id) == null) {
            throw exception(PROTOCOL_CATEGORY_NOT_EXISTS);
        }
    }

    @Override
    public ProtocolCategoryDO getProtocolCategory(Long id) {
        return protocolCategoryMapper.selectById(id);
    }

    @Override
    public PageResult<ProtocolCategoryDO> getProtocolCategoryPage(ProtocolCategoryPageReqVO pageReqVO) {
        return protocolCategoryMapper.selectPage(pageReqVO);
    }

    @Override
    public ProtocolCategoryDO getProtocolCategoryByCategoryCode(String categoryCode) {
        if (categoryCode == null || categoryCode.isEmpty()) {
            return null;
        }
        // 调用 Mapper 的封装方法
        return protocolCategoryMapper.selectByCategoryCode(categoryCode);
    }

}