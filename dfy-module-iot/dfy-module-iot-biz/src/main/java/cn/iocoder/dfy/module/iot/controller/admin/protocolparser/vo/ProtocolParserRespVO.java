package cn.iocoder.dfy.module.iot.controller.admin.protocolparser.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 协议解析器配置表 - 支持动态协议解析 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProtocolParserRespVO {

    @Schema(description = "协议解析ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20915")
    @ExcelProperty("协议解析ID")
    private Long id;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "解析器编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("解析器编码")
    private String parserCode;

    @Schema(description = "解析器名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("解析器名称")
    private String parserName;

    @Schema(description = "描述", example = "你猜")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "帧识别方式: header_trailer - 包头+包尾 header_length  - 包头+长度字段 fixed_length   - 固定长度 delimiter      - 分隔符 json           - JSON格式 custom         - 自定义解析器", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("帧识别方式: header_trailer - 包头+包尾 header_length  - 包头+长度字段 fixed_length   - 固定长度 delimiter      - 分隔符 json           - JSON格式 custom         - 自定义解析器")
    private String frameDetection;

    @Schema(description = "包头字节(HEX): FFFF/AABBCCDD")
    @ExcelProperty("包头字节(HEX): FFFF/AABBCCDD")
    private String headerHex;

    @Schema(description = "包头字节数")
    @ExcelProperty("包头字节数")
    private Integer headerLength;

    @Schema(description = "包尾字节(HEX): FA/0A")
    @ExcelProperty("包尾字节(HEX): FA/0A")
    private String trailerHex;

    @Schema(description = "长度字段偏移量")
    @ExcelProperty("长度字段偏移量")
    private Integer lengthFieldOffset;

    @Schema(description = "长度字段字节数")
    @ExcelProperty("长度字段字节数")
    private Integer lengthFieldLength;

    @Schema(description = "字节序: big/little")
    @ExcelProperty("字节序: big/little")
    private String byteOrder;

    @Schema(description = "字段解析规则JSON")
    @ExcelProperty("字段解析规则JSON")
    private Map<String, Object> fieldSchema;

    @Schema(description = "命令码映射JSON")
    @ExcelProperty("命令码映射JSON")
    private Map<String, Object> commandMapping;

    @Schema(description = "是否启用")
    @ExcelProperty("是否启用")
    private Boolean isActive;

    @Schema(description = "固定数据长度（fixed_length模式）")
    @ExcelProperty("固定数据长度（fixed_length模式）")
    private Integer fixedDataLength;

    @Schema(description = "分隔符（delimiter模式）")
    @ExcelProperty("分隔符（delimiter模式）")
    private String delimiter;

    @Schema(description = "JSON命令字段名（json模式）")
    @ExcelProperty("JSON命令字段名（json模式）")
    private String jsonCommandField;

    @Schema(description = "JSON数据字段名（json模式）")
    @ExcelProperty("JSON数据字段名（json模式）")
    private String jsonDataField;

    @Schema(description = "自定义解析器类名（custom模式）")
    @ExcelProperty("自定义解析器类名（custom模式）")
    private String customParserClass;

    @Schema(description = "自定义配置JSON（custom模式）")
    @ExcelProperty("自定义配置JSON（custom模式）")
    private String customConfig;

}