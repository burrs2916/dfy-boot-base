package cn.iocoder.dfy.module.infra.framework.file.config;

import cn.iocoder.dfy.module.infra.framework.file.core.client.FileClientFactory;
import cn.iocoder.dfy.module.infra.framework.file.core.client.FileClientFactoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文件配置类
 *
 * @author 鼎飞益智源码
 */
@Configuration(proxyBeanMethods = false)
public class DfyFileAutoConfiguration {

    @Bean
    public FileClientFactory fileClientFactory() {
        return new FileClientFactoryImpl();
    }

}
