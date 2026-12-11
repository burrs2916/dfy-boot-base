package cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ProtocolInstanceKtDO 编译测试
 */
public class ProtocolInstanceKtCompileTest {

    @Test
    public void testKotlinDOInstantiation() {
        // 测试 Kotlin DO 类是否能正确实例化
        cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance.ProtocolInstanceKtDO instance = 
            new cn.iocoder.dfy.module.iot.dal.dataobject.protocolinstance.ProtocolInstanceKtDO();
        
        assertNotNull(instance);
        
        // 测试设置和获取属性
        instance.setProtocolCode("TEST_PROTOCOL");
        instance.setInstanceCode("TEST-001");
        instance.setInstanceName("测试实例");
        instance.setInstanceScope("TENANT");
        instance.setDesiredState("RUNNING");
        instance.setRuntimeState("STOPPED");
        instance.setControlVersion(1L);
        instance.setBindHost("localhost");
        instance.setBindPort(8080);
        instance.setConfig("{}");
        instance.setRuntimeId("runtime-123");
        instance.setErrorCount(0);
        instance.setGatewayId(1L);
        instance.setEnvironment("test");
        instance.setEnabled(true);
        instance.setVisible(true);
        instance.setEndpointRole("SERVER");
        
        assertEquals("TEST_PROTOCOL", instance.getProtocolCode());
        assertEquals("TEST-001", instance.getInstanceCode());
        assertEquals("测试实例", instance.getInstanceName());
        assertEquals("TENANT", instance.getInstanceScope());
        assertEquals("RUNNING", instance.getDesiredState());
        assertEquals("STOPPED", instance.getRuntimeState());
        assertEquals(Long.valueOf(1L), instance.getControlVersion());
        assertEquals("localhost", instance.getBindHost());
        assertEquals(Integer.valueOf(8080), instance.getBindPort());
        assertEquals("{}", instance.getConfig());
        assertEquals("runtime-123", instance.getRuntimeId());
        assertEquals(Integer.valueOf(0), instance.getErrorCount());
        assertEquals(Long.valueOf(1L), instance.getGatewayId());
        assertEquals("test", instance.getEnvironment());
        assertEquals(Boolean.TRUE, instance.getEnabled());
        assertEquals(Boolean.TRUE, instance.getVisible());
        assertEquals("SERVER", instance.getEndpointRole());
    }
}