package cn.iocoder.dfy.module.iot.dal.dataobject.edgenode;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.dfy.framework.mybatis.core.dataobject.BaseDO;

/**
 * 节点信息 DO
 *
 * @author dfy
 */
@TableName("iot_edge_node")
@KeySequence("iot_edge_node_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EdgeNodeDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 节点ID
     */
    private String nodeId;
    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 在线状态
     */
    private Boolean online;
    /**
     * 最后上线时间
     */
    private LocalDateTime lastOnlineTime;
    /**
     * 纬度
     */
    private BigDecimal latitude;
    /**
     * 最后离线时间
     */
    private LocalDateTime lastOfflineTime;
    /**
     * 经度
     */
    private BigDecimal longitude;
    /**
     * 海拔（米）
     */
    private BigDecimal altitude;
    /**
     * 位置名称
     */
    private String locationName;
    /**
     * 详细地址
     */
    private String address;
    /**
     * 区域（省市区）
     */
    private String region;
    /**
     * 描述
     */
    private String description;
    /**
     * 备注
     */
    private String remark;

}