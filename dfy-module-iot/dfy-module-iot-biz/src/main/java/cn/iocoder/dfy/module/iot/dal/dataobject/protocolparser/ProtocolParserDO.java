package cn.iocoder.dfy.module.iot.dal.dataobject.protocolparser;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO;

/**
 * 协议解析器配置表 - 支持动态协议解析 DO
 *
 * @author dfy
 */
@TableName("iot_protocol_parser")
@KeySequence("iot_protocol_parser_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProtocolParserDO extends BaseDO {

    /**
     * 协议解析ID
     */
    @TableId
    private Long id;
    /**
     * 解析器编码
     */
    private String parserCode;
    /**
     * 解析器名称
     */
    private String parserName;
    /**
     * 描述
     */
    private String description;
    /**
     * 帧识别方式:
     header_trailer - 包头+包尾
     header_length  - 包头+长度字段
     fixed_length   - 固定长度
     delimiter      - 分隔符
     json           - JSON格式
     custom         - 自定义解析器
     */
    private String frameDetection;
    /**
     * 包头字节(HEX): FFFF/AABBCCDD
     */
    private String headerHex;
    /**
     * 包头字节数
     */
    private Integer headerLength;
    /**
     * 包尾字节(HEX): FA/0A
     */
    private String trailerHex;
    /**
     * 长度字段偏移量
     */
    private Integer lengthFieldOffset;
    /**
     * 长度字段字节数
     */
    private Integer lengthFieldLength;
    /**
     * 字节序: big/little
     */
    private String byteOrder;
    /**
     * 字段解析规则JSON
     */
    private String fieldSchema;
    /**
     * 命令码映射JSON
     */
    private String commandMapping;
    /**
     * 是否启用
     */
    private Integer isActive;
    /**
     * 固定数据长度（fixed_length模式）
     */
    private Integer fixedDataLength;
    /**
     * 分隔符（delimiter模式）
     */
    private String delimiter;
    /**
     * JSON命令字段名（json模式）
     */
    private String jsonCommandField;
    /**
     * JSON数据字段名（json模式）
     */
    private String jsonDataField;
    /**
     * 自定义解析器类名（custom模式）
     */
    private String customParserClass;
    /**
     * 自定义配置JSON（custom模式）
     */
    private String customConfig;

}