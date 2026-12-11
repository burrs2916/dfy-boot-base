package cn.iocoder.dfy.module.iot.service.data;


import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.log.IotDeviceLogPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.device.vo.log.IotDeviceLogSaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.device.IotDeviceLogDO;
import cn.iocoder.dfy.module.iot.dal.mysql.device.IotDeviceLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import javax.annotation.Resource;
import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.iot.enums.ErrorCodeConstants.DEVICE_LOG_NOT_EXISTS;

/**
 * 设备日志 Service 实现类
 *
 * @author dfy
 */
@Service
@Validated
public class IotDeviceLogServiceImpl implements IotDeviceLogService {

    @Resource
    private IotDeviceLogMapper deviceLogMapper;

    @Override
    public String createDeviceLog(IotDeviceLogSaveReqVO createReqVO) {
        // 插入
        IotDeviceLogDO deviceLog = BeanUtils.toBean(createReqVO, IotDeviceLogDO.class);
        deviceLogMapper.insert(deviceLog);
        // 返回
        return deviceLog.getId();
    }

    @Override
    public void updateDeviceLog(IotDeviceLogSaveReqVO updateReqVO) {
        // 校验存在
        validateDeviceLogExists(updateReqVO.getId());
        // 更新
        IotDeviceLogDO updateObj = BeanUtils.toBean(updateReqVO, IotDeviceLogDO.class);
        deviceLogMapper.updateById(updateObj);
    }

    @Override
    public void deleteDeviceLog(String id) {
        // 校验存在
        validateDeviceLogExists(id);
        // 删除
        deviceLogMapper.deleteById(id);
    }

    private void validateDeviceLogExists(String id) {
        if (deviceLogMapper.selectById(id) == null) {
            throw exception(DEVICE_LOG_NOT_EXISTS);
        }
    }

    @Override
    public IotDeviceLogDO getDeviceLog(String id) {
        return deviceLogMapper.selectById(id);
    }

    @Override
    public PageResult<IotDeviceLogDO> getDeviceLogPage(IotDeviceLogPageReqVO pageReqVO) {
        return deviceLogMapper.selectPage(pageReqVO);
    }

}