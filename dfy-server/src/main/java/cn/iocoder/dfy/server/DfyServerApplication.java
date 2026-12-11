package cn.iocoder.dfy.server;

import cn.iocoder.dfy.module.iot.config.VertxConfig;
import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * 项目的启动类
 *
 * @author 鼎飞益智源码
 */
@SuppressWarnings("SpringComponentScan") // 忽略 IDEA 无法识别 ${dfy.info.base-package}
@SpringBootApplication(scanBasePackages = {"${dfy.info.base-package}.server", "${dfy.info.base-package}.module","org.jeecg", "com.jeecg"})
@Import(VertxConfig.class)
public class DfyServerApplication {

    public static void main(String[] args) {

        SpringApplication.run(DfyServerApplication.class, args);

    }

}
