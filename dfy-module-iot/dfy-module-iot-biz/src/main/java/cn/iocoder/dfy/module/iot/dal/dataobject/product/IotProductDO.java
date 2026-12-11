package cn.iocoder.dfy.module.iot.dal.dataobject.product;

import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO;

/**
 * IoT 产品 DO
 *
 * @author dfy
 */
@TableName("iot_product")
@KeySequence("iot_product_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IotProductDO extends BaseDO {

    /**
     * 产品ID
     */
    @TableId
    private Long id;
    /**
     * 产品名称
     */
    private String name;
    /**
     * 厂商名称
     */
    private String companyName;
    /**
     * 产品标识
     */
    private String productKey;
    /**
     * 产品编码（从协议解析，如 18=喷雾集控器）
     */
    private Integer productCode;
    /**
     * 产品分类编号
     */
    private Long categoryId;
    /**
     * 产品图标
     */
    private String icon;
    /**
     * 产品图片
     */
    private String picUrl;
    /**
     * 产品描述
     */
    private String description;
    /**
     * 产品状态
     */
    private Integer status;
    /**
     * 设备类型
     */
    private Integer deviceType;
    /**
     * 接入网关协议类型
     */
    private Integer protocolType;
    /**
     * 协议实例编码
     */
    private String instanceCode;
    /**
     * 产品标签
     */
    private String productTags;

}