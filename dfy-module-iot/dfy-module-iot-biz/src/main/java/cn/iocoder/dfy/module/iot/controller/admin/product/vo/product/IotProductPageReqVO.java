package cn.iocoder.dfy.module.iot.controller.admin.product.vo.product;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.dfy.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - IoT 产品分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class IotProductPageReqVO extends PageParam {

    @Schema(description = "产品名称", example = "lwc")
    private String name;

    @Schema(description = "厂商名称", example = "华为")
    private String companyName;

    @Schema(description = "产品标识")
    private String productKey;

    @Schema(description = "产品编码", example = "18")
    private Integer productCode;

    @Schema(description = "产品分类编号", example = "9296")
    private Long categoryId;

    @Schema(description = "产品分类编号列表（用于查询多个分类）", example = "[1, 2, 3]")
    private List<Long> categoryIds;

    @Schema(description = "产品图标")
    private String icon;

    @Schema(description = "产品图片", example = "https://www.iocoder.cn")
    private String picUrl;

    @Schema(description = "产品描述", example = "你说的对")
    private String description;

    @Schema(description = "产品状态", example = "2")
    private Integer status;

    @Schema(description = "设备类型", example = "2")
    private Integer deviceType;

    @Schema(description = "接入网关协议类型", example = "1")
    private Integer protocolType;

    @Schema(description = "协议实例编码", example = "ProtocolInstanceProtocolCode080669749125394923598742")
    private String instanceCode;

    @Schema(description = "产品标签", example = "喷雾,降尘")
    private String productTags;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}