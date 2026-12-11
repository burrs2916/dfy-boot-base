package cn.iocoder.dfy.module.iot.controller.admin.edgenode.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.dfy.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 节点信息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EdgeNodePageReqVO extends PageParam {

    @Schema(description = "节点ID", example = "19191")
    private String nodeId;

    @Schema(description = "节点名称", example = "王五")
    private String nodeName;

    @Schema(description = "在线状态")
    private Boolean online;

    @Schema(description = "最后上线时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] lastOnlineTime;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "最后离线时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] lastOfflineTime;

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

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}