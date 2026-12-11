package cn.iocoder.dfy.module.system.controller.admin.health;


import cn.iocoder.dfy.framework.common.pojo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "管理后台 - 健康检查")
@RestController
@RequestMapping("/system/health")
public class HealthController {


    @GetMapping("/check")
    @PermitAll
    @Operation(summary = "检查控制云端健康状态", description = "用于前端检查控制云端是否正常运行")
    public CommonResult<Map<String, Object>> check() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("service", "dfy-boot-base");
        healthInfo.put("message", "运行正常"); // 状态描述
        healthInfo.put("timestamp", System.currentTimeMillis());
        return CommonResult.success(healthInfo);
    }

}
