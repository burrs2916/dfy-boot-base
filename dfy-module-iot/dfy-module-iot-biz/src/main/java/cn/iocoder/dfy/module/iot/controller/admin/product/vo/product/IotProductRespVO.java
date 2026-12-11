package cn.iocoder.dfy.module.iot.controller.admin.product.vo.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - IoT 产品 Response VO")
@Data
@ExcelIgnoreUnannotated
public class IotProductRespVO {

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27054")
    @ExcelProperty("产品ID")
    private Long id;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "lwc")
    @ExcelProperty("产品名称")
    private String name;

    @Schema(description = "厂商名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "华为")
    @ExcelProperty("厂商名称")
    private String companyName;

    @Schema(description = "产品标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("产品标识")
    private String productKey;

    @Schema(description = "产品编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "18")
    @ExcelProperty("产品编码")
    private Integer productCode;

    @Schema(description = "产品分类编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "9296")
    @ExcelProperty("产品分类编号")
    private Long categoryId;

    @Schema(description = "产品分类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("产品分类")
    private String categoryName;

    @Schema(description = "产品图标")
    @ExcelProperty("产品图标")
    private String icon;

    @Schema(description = "产品图片", example = "https://www.iocoder.cn")
    @ExcelProperty("产品图片")
    private String picUrl;

    @Schema(description = "产品描述", example = "你说的对")
    @ExcelProperty("产品描述")
    private String description;

    @Schema(description = "产品状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("产品状态")
    private Integer status;

    @Schema(description = "设备类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("设备类型")
    private Integer deviceType;

    @Schema(description = "接入网关协议类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("接入网关协议类型")
    private Integer protocolType;

    @Schema(description = "协议实例编码", example = "ProtocolInstanceProtocolCode080669749125394923598742")
    @ExcelProperty("协议实例编码")
    private String instanceCode;

    @Schema(description = "设备总数")
    private Long deviceCount;

    @Schema(description = "在线设备数")
    private Long onlineCount;

    @Schema(description = "离线设备数")
    private Long offlineCount;

    @Schema(description = "产品标签", example = "喷雾,降尘")
    @ExcelProperty("产品标签")
    private String productTags;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

}