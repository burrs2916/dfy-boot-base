package cn.iocoder.dfy.module.iot.service.protocoldefinition;

import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.module.iot.controller.admin.protocoldefinition.vo.ProtocolDefinitionPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.protocoldefinition.vo.ProtocolDefinitionSaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.protocoldefinition.ProtocolDefinitionDO;
import cn.iocoder.dfy.module.iot.dal.mysql.protocoldefinition.ProtocolDefinitionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;

import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants.PROTOCOL_DEFINITION_NOT_EXISTS;

/**
 * 协议定义 Service 实现类
 *
 * @author dfy
 */
@Service
@Validated
public class ProtocolDefinitionServiceImpl implements ProtocolDefinitionService {

    @Resource
    private ProtocolDefinitionMapper protocolDefinitionMapper;

    @Override
    public Long createProtocolDefinition(ProtocolDefinitionSaveReqVO createReqVO) {
        // 插入
        ProtocolDefinitionDO protocolDefinition = BeanUtils.toBean(createReqVO, ProtocolDefinitionDO.class);
        protocolDefinitionMapper.insert(protocolDefinition);
        // 返回
        return protocolDefinition.getId();
    }

    @Override
    public void updateProtocolDefinition(ProtocolDefinitionSaveReqVO updateReqVO) {
        // 校验存在
        validateProtocolDefinitionExists(updateReqVO.getId());
        // 更新
        ProtocolDefinitionDO updateObj = BeanUtils.toBean(updateReqVO, ProtocolDefinitionDO.class);
        protocolDefinitionMapper.updateById(updateObj);
    }

    @Override
    public void deleteProtocolDefinition(Long id) {
        // 校验存在
        validateProtocolDefinitionExists(id);
        // 删除
        protocolDefinitionMapper.deleteById(id);
    }

    private void validateProtocolDefinitionExists(Long id) {
        if (protocolDefinitionMapper.selectById(id) == null) {
            throw exception(PROTOCOL_DEFINITION_NOT_EXISTS);
        }
    }

    @Override
    public ProtocolDefinitionDO getProtocolDefinition(Long id) {
        return protocolDefinitionMapper.selectById(id);
    }

    @Override
    public PageResult<ProtocolDefinitionDO> getProtocolDefinitionPage(ProtocolDefinitionPageReqVO pageReqVO) {
        return protocolDefinitionMapper.selectPage(pageReqVO);
    }

    // java
    @Override
    public ProtocolDefinitionDO getProtocolDefinitionByProtocolCode(String protocolCode) {
        if (protocolCode == null || protocolCode.isEmpty()) {
            return null;
        }
        // 使用 MyBatis-Plus 的 LambdaQueryWrapper 进行查询，如果项目使用 LambdaQueryWrapperX，也可替换为其实现
        return protocolDefinitionMapper.selectOne(
                new  LambdaQueryWrapper<ProtocolDefinitionDO>()
                        .eq(ProtocolDefinitionDO::getCode, protocolCode)
        );
    }
}