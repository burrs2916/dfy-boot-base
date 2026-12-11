package cn.iocoder.dfy.module.iot.controller.admin.protocolparser.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.dfy.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 协议解析器配置表 - 支持动态协议解析分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProtocolParserPageReqVO extends PageParam {

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "解析器编码")
    private String parserCode;

    @Schema(description = "解析器名称", example = "张三")
    private String parserName;

    @Schema(description = "描述", example = "你猜")
    private String description;

    @Schema(description = "帧识别方式: header_trailer - 包头+包尾 header_length  - 包头+长度字段 fixed_length   - 固定长度 delimiter      - 分隔符 json           - JSON格式 custom         - 自定义解析器")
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
    private String fieldSchema;

    @Schema(description = "命令码映射JSON")
    private String commandMapping;

    @Schema(description = "是否启用")
    private Integer isActive;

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