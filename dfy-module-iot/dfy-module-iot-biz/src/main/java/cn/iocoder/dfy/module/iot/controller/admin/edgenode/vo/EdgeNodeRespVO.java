package cn.iocoder.dfy.module.iot.controller.admin.edgenode.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 节点信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class EdgeNodeRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "24286")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19191")
    @ExcelProperty("节点ID")
    private String nodeId;

    @Schema(description = "节点名称", example = "王五")
    @ExcelProperty("节点名称")
    private String nodeName;

    @Schema(description = "在线状态", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("在线状态")
    private Boolean online;

    @Schema(description = "最后上线时间")
    @ExcelProperty("最后上线时间")
    private LocalDateTime lastOnlineTime;

    @Schema(description = "纬度")
    @ExcelProperty("纬度")
    private BigDecimal latitude;

    @Schema(description = "最后离线时间")
    @ExcelProperty("最后离线时间")
    private LocalDateTime lastOfflineTime;

    @Schema(description = "经度")
    @ExcelProperty("经度")
    private BigDecimal longitude;

    @Schema(description = "海拔（米）")
    @ExcelProperty("海拔（米）")
    private BigDecimal altitude;

    @Schema(description = "位置名称", example = "lwc")
    @ExcelProperty("位置名称")
    private String locationName;

    @Schema(description = "详细地址")
    @ExcelProperty("详细地址")
    private String address;

    @Schema(description = "区域（省市区）")
    @ExcelProperty("区域（省市区）")
    private String region;

    @Schema(description = "描述", example = "你说的对")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;
}