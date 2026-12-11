package cn.iocoder.dfy.module.iot.controller.admin.edgenode.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 节点信息新增/修改 Request VO")
@Data
public class EdgeNodeSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "24286")
    private Long id;

    @Schema(description = "节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19191")
    @NotEmpty(message = "节点ID不能为空")
    private String nodeId;

    @Schema(description = "节点名称", example = "王五")
    private String nodeName;

    @Schema(description = "在线状态", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "在线状态不能为空")
    private Boolean online;

    @Schema(description = "最后上线时间")
    private LocalDateTime lastOnlineTime;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "最后离线时间")
    private LocalDateTime lastOfflineTime;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "海拔（米）")
    private BigDecimal altitude;

    @Schema(description = "位置名称", example = "lwc")
    private String locationName;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "区域（省市区）")
    private String region;

    @Schema(description = "描述", example = "你说的对")
    private String description;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}