package cn.iocoder.dfy.module.iot.service.protocolinstance;

import cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance.ProtocolInstanceKtDO;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import cn.iocoder.dfy.module.iot.controller.admin.protocolinstance.vo.*;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;

import cn.iocoder.dfy.module.iot.dal.mysql.protocolinstance.ProtocolInstanceMapper;

import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants.*;

/**
 * 协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护 Service 实现类
 *
 * @author dfy
 */
@Service
@Validated
public class ProtocolInstanceServiceImpl implements ProtocolInstanceService {

    @Resource
    private ProtocolInstanceMapper protocolInstanceMapper;

    @Override
    public Long createProtocolInstance(ProtocolInstanceSaveReqVO createReqVO) {
        // 插入
        ProtocolInstanceKtDO protocolInstance = BeanUtils.toBean(createReqVO, ProtocolInstanceKtDO.class);
        protocolInstanceMapper.insert(protocolInstance);
        // 返回
        return protocolInstance.getId();
    }

    @Override
    public void updateProtocolInstance(ProtocolInstanceSaveReqVO updateReqVO) {
        // 校验存在
        validateProtocolInstanceExists(updateReqVO.getId());
        
        // 获取现有实例
        ProtocolInstanceKtDO existingInstance = protocolInstanceMapper.selectById(updateReqVO.getId());
        if (existingInstance == null) {
            throw exception(PROTOCOL_INSTANCE_NOT_EXISTS);
        }
        
        // 更新
        ProtocolInstanceKtDO updateObj = BeanUtils.toBean(updateReqVO, ProtocolInstanceKtDO.class);
        
        // 保护运行时字段，不允许通过管理界面修改
        updateObj.setRuntimeState(existingInstance.getRuntimeState());
        updateObj.setRuntimeId(existingInstance.getRuntimeId());
        updateObj.setLastHeartbeat(existingInstance.getLastHeartbeat());
        updateObj.setLastError(existingInstance.getLastError());
        updateObj.setErrorCount(existingInstance.getErrorCount());
        
        protocolInstanceMapper.updateById(updateObj);
    }

    @Override
    public void deleteProtocolInstance(Long id) {
        // 校验存在
        validateProtocolInstanceExists(id);
        // 删除
        protocolInstanceMapper.deleteById(id);
    }

    private void validateProtocolInstanceExists(Long id) {
        if (protocolInstanceMapper.selectById(id) == null) {
            throw exception(PROTOCOL_INSTANCE_NOT_EXISTS);
        }
    }

    @Override
    public ProtocolInstanceKtDO getProtocolInstance(Long id) {
        return protocolInstanceMapper.selectById(id);
    }

    @Override
    public PageResult<ProtocolInstanceKtDO> getProtocolInstancePage(ProtocolInstancePageReqVO pageReqVO) {
        return protocolInstanceMapper.selectPage(pageReqVO);
    }

    @Override
    public ProtocolInstanceKtDO getProtocolInstanceByInstanceCode(String instanceCode) {
        if (instanceCode == null || instanceCode.isEmpty()) {
            return null;
        }
        // 假定 Mapper 提供 selectByInstanceCode 方法，按需调整
        return protocolInstanceMapper.selectByInstanceCode(instanceCode);
    }

    @Override
    public void updateHeartbeat(HeartbeatReqVO heartbeatReqVO) {
        // 1. 参数校验
        if (heartbeatReqVO.getInstanceCode() == null || heartbeatReqVO.getInstanceCode().trim().isEmpty()) {
            throw exception(PROTOCOL_INSTANCE_NOT_EXISTS);
        }

        // 2. 根据 instanceCode 查询协议实例
        ProtocolInstanceKtDO instance = protocolInstanceMapper.selectByInstanceCode(heartbeatReqVO.getInstanceCode());
        if (instance == null) {
            throw exception(PROTOCOL_INSTANCE_NOT_EXISTS);
        }

        // 3. 判断是否需要更新
        boolean needUpdate = false;

        // 检查状态是否需要更新
        if (heartbeatReqVO.getRuntimeState() != null && !heartbeatReqVO.getRuntimeState().trim().isEmpty()) {
            if (!heartbeatReqVO.getRuntimeState().equals(instance.getRuntimeState())) {
                needUpdate = true;
            }
        }

        // 检查心跳时间是否需要更新
        if (heartbeatReqVO.getLastHeartbeat() != null) {
            LocalDateTime newHeartbeat = LocalDateTime.ofInstant(heartbeatReqVO.getLastHeartbeat(), ZoneId.systemDefault());
            if (instance.getLastHeartbeat() == null || newHeartbeat.isAfter(instance.getLastHeartbeat())) {
                needUpdate = true;
            }
        } else {
            needUpdate = true;
        }

        // 检查 runtimeId 是否需要更新
        if (heartbeatReqVO.getRuntimeId() != null && !heartbeatReqVO.getRuntimeId().trim().isEmpty()) {
            if (!heartbeatReqVO.getRuntimeId().equals(instance.getRuntimeId())) {
                needUpdate = true;
            }
        }

        // 4. 如果不需要更新，直接返回
        if (!needUpdate) {
            return;
        }

        // 5. 构建更新对象
        ProtocolInstanceKtDO updateDO = new ProtocolInstanceKtDO();
        updateDO.setId(instance.getId());

        // 更新 runtimeId
        if (heartbeatReqVO.getRuntimeId() != null && !heartbeatReqVO.getRuntimeId().trim().isEmpty()) {
            updateDO.setRuntimeId(heartbeatReqVO.getRuntimeId());
        }

        // 更新最后心跳时间（直接使用 LocalDateTime）
        if (heartbeatReqVO.getLastHeartbeat() != null) {
            updateDO.setLastHeartbeat(LocalDateTime.ofInstant(heartbeatReqVO.getLastHeartbeat(), ZoneId.systemDefault()));
        } else {
            updateDO.setLastHeartbeat(LocalDateTime.now());
        }

        // 更新运行状态
        if (heartbeatReqVO.getRuntimeState() != null && !heartbeatReqVO.getRuntimeState().trim().isEmpty()) {
            updateDO.setRuntimeState(heartbeatReqVO.getRuntimeState());

            // 如果状态变为 RUNNING，清空错误信息
            if ("RUNNING".equals(heartbeatReqVO.getRuntimeState())) {
                updateDO.setLastError(null);
                updateDO.setErrorCount(0);
            }
        }

        // 6. 更新数据库
        int updated = protocolInstanceMapper.updateById(updateDO);
        if (updated == 0) {
            throw exception(PROTOCOL_INSTANCE_NOT_EXISTS);
        }
    }

    @Override
    public List<ProtocolInstanceKtDO> getProtocolInstanceList(ProtocolInstanceListReqVO reqVO) {
        List<ProtocolInstanceKtDO> list = protocolInstanceMapper.selectList(reqVO);
        return list;
    }


    @Override
    public void updateRuntimeState(ProtocolInstanceUpdateReqKtVO updateReqVO) {
        if (updateReqVO == null || updateReqVO.getId() == null) {
            throw exception(PROTOCOL_INSTANCE_NOT_EXISTS);
        }

        // 确认存在
        validateProtocolInstanceExists(updateReqVO.getId());

        // 读取现有记录，避免覆盖未传字段
        ProtocolInstanceKtDO existing = protocolInstanceMapper.selectById(updateReqVO.getId());
        if (existing == null) {
            throw exception(PROTOCOL_INSTANCE_NOT_EXISTS);
        }

        // 仅修改需要变更的字段：runtimeState（其它字段保持不变）
        boolean changed = false;
        if (updateReqVO.getRuntimeState() != null && !updateReqVO.getRuntimeState().equals(existing.getRuntimeState())) {
            existing.setRuntimeState(updateReqVO.getRuntimeState());
            changed = true;

            // 若需要，在 RUNNING 时清除错误相关信息（原逻辑）
            if ("RUNNING".equals(updateReqVO.getRuntimeState())) {
                existing.setLastError(null);
                existing.setErrorCount(0);
            }
        }

        if (!changed) {
            return; // 无需更新
        }

        int updated = protocolInstanceMapper.updateById(existing);
        if (updated == 0) {
            throw exception(PROTOCOL_INSTANCE_NOT_EXISTS);
        }
    }

    @Override
    public void updateProtocolInstanceState(String instanceCode, String state, String runtimeId) {
        if (instanceCode == null || instanceCode.trim().isEmpty()) {
            return;
        }

        if (state == null || state.trim().isEmpty()) {
            return;
        }

        // 1. 根据 instanceCode 查询协议实例
        ProtocolInstanceKtDO instance = protocolInstanceMapper.selectByInstanceCode(instanceCode);
        if (instance == null) {
            return;
        }

        // 2. 判断是否需要更新
        // 如果状态相同且 runtimeId 相同，不需要更新
        if (state.equals(instance.getRuntimeState()) &&
            (runtimeId == null || runtimeId.trim().isEmpty() || runtimeId.equals(instance.getRuntimeId()))) {
            return;
        }

        // 3. 构建更新对象
        ProtocolInstanceKtDO updateDO = new ProtocolInstanceKtDO();
        updateDO.setId(instance.getId());
        updateDO.setRuntimeState(state);
        updateDO.setLastHeartbeat(LocalDateTime.now());

        if (runtimeId != null && !runtimeId.trim().isEmpty()) {
            updateDO.setRuntimeId(runtimeId);
        }

        // 如果状态变为 RUNNING，清空错误信息
        if ("RUNNING".equalsIgnoreCase(state)) {
            updateDO.setLastError(null);
            updateDO.setErrorCount(0);
        }

        // 4. 更新数据库
        int updated = protocolInstanceMapper.updateById(updateDO);
        if (updated == 0) {
            throw exception(PROTOCOL_INSTANCE_NOT_EXISTS);
        }
    }

    @Override
    public List<ProtocolInstanceKtDO> getProtocolInstanceListByNodeId(String nodeId) {
        if (nodeId == null || nodeId.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return protocolInstanceMapper.selectListByNodeId(nodeId);
    }

    @Override
    public int updateProtocolInstanceStateByNodeId(String nodeId, String runtimeState) {
        if (nodeId == null || nodeId.trim().isEmpty()) {
            return 0;
        }
        if (runtimeState == null || runtimeState.trim().isEmpty()) {
            return 0;
        }
        return protocolInstanceMapper.updateRuntimeStateByNodeId(nodeId, runtimeState);
    }

}