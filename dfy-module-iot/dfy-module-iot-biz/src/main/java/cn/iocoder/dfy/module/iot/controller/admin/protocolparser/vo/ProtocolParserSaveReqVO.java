package cn.iocoder.dfy.module.iot.controller.admin.protocolparser.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 协议解析器配置表 - 支持动态协议解析新增/修改 Request VO")
@Data
public class ProtocolParserSaveReqVO {

    @Schema(description = "协议解析ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20915")
    private Long id;

    @Schema(description = "解析器编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "解析器编码不能为空")
    private String parserCode;

    @Schema(description = "解析器名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "解析器名称不能为空")
    private String parserName;

    @Schema(description = "描述", example = "你猜")
    private String description;

    @Schema(description = "帧识别方式: header_trailer - 包头+包尾 header_length  - 包头+长度字段 fixed_length   - 固定长度 delimiter      - 分隔符 json           - JSON格式 custom         - 自定义解析器", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "帧识别方式: header_trailer - 包头+包尾 header_length  - 包头+长度字段 fixed_length   - 固定长度 delimiter      - 分隔符 json           - JSON格式 custom         - 自定义解析器不能为空")
    private String frameDetection;

    @Schema(description = "包头字节(HEX): FFFF/AABBCCDD")
    private String headerHex;

    @Schema(description = "包头字节数")
    private Integer headerLength;

    @Schema(description = "包尾字节(HEX): FA/0A")
    private String trailerHex;

    @Schema(description = "长度字段偏移量")
    private Integer lengthFieldOffset;

    @Schema(description = "长度字段字节数")
    private Integer lengthFieldLength;

    @Schema(description = "字节序: big/little")
    private String byteOrder;

    @Schema(description = "字段解析规则JSON")
    private Map<String, Object> fieldSchema;

    @Schema(description = "命令码映射JSON")
    private Map<String, Object> commandMapping;

    @Schema(description = "是否启用")
    private Boolean isActive;

    @Schema(description = "固定数据长度（fixed_length模式）")
    private Integer fixedDataLength;

    @Schema(description = "分隔符（delimiter模式）")
    private String delimiter;

    @Schema(description = "JSON命令字段名（json模式）")
    private String jsonCommandField;

    @Schema(description = "JSON数据字段名（json模式）")
    private String jsonDataField;

    @Schema(description = "自定义解析器类名（custom模式）")
    private String customParserClass;

    @Schema(description = "自定义配置JSON（custom模式）")
    private String customConfig;

}