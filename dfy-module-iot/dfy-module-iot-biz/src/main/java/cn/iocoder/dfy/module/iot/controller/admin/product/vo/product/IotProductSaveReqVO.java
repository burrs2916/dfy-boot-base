package cn.iocoder.dfy.module.iot.controller.admin.product.vo.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - IoT 产品新增/修改 Request VO")
@Data
public class IotProductSaveReqVO {

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27054")
    private Long id;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "lwc")
    @NotEmpty(message = "产品名称不能为空")
    private String name;

    @Schema(description = "厂商名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "华为")
    @NotEmpty(message = "厂商名称不能为空")
    private String companyName;

    @Schema(description = "产品标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "产品标识不能为空")
    private String productKey;

    @Schema(description = "产品编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "18")
    @NotNull(message = "产品编码不能为空")
    private Integer productCode;

    @Schema(description = "产品分类编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "9296")
    @NotNull(message = "产品分类编号不能为空")
    private Long categoryId;

    @Schema(description = "产品图标")
    private String icon;

    @Schema(description = "产品图片", example = "https://www.iocoder.cn")
    private String picUrl;

    @Schema(description = "产品描述", example = "你说的对")
    private String description;

    @Schema(description = "产品状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "产品状态不能为空")
    private Integer status;

    @Schema(description = "设备类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "设备类型不能为空")
    private Integer deviceType;

    @Schema(description = "接入网关协议类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "接入网关协议类型不能为空")
    private Integer protocolType;

    @Schema(description = "协议实例编码", example = "ProtocolInstanceProtocolCode080669749125394923598742")
    private String instanceCode;

    @Schema(description = "产品标签", example = "喷雾,降尘")
    private String productTags;

}