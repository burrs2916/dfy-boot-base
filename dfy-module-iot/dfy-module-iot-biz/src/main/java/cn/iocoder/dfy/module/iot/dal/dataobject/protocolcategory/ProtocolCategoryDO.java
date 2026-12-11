package cn.iocoder.dfy.module.iot.dal.dataobject.protocolcategory;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO;

/**
 * 协议分类 DO
 *
 * @author dfy
 */
@TableName("iot_protocol_category")
@KeySequence("iot_protocol_category_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProtocolCategoryDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 分类标识（如transport/application/industrial）
     */
    private String code;
    /**
     * 分类名称
     */
    private String name;
    /**
     * 分类描述
     */
    private String description;
    /**
     * 备注
     */
    private String remark;
    /**
     * 显示顺序（数值越小越靠前）
     */
    private Integer sort;
    /**
     * 是否对前端可见：1-是，0-否
     */
    private Boolean visible;
    /**
     * 扩展字段（预留）
     */
    private String ext;

}