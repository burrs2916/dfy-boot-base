package cn.iocoder.dfy.module.infra.service.job;

import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 定时任务初始化器
 * 在应用启动时，自动同步数据库中的定时任务到 Quartz 调度器
 *
 * @author 鼎飞益智源码
 */
@Component
@Slf4j
public class JobInitializer implements InitializingBean {

    @Resource
    private JobService jobService;

    @Override
    public void afterPropertiesSet() throws Exception {
        try {
            log.info("[afterPropertiesSet][开始同步定时任务]");
            jobService.syncJob();
            log.info("[afterPropertiesSet][同步定时任务完成]");
        } catch (SchedulerException e) {
            log.error("[afterPropertiesSet][同步定时任务失败]", e);
            throw e;
        }
    }
}
