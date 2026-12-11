package cn.iocoder.dfy.module.iot.enums;

import cn.iocoder.dfy.framework.common.exception.ErrorCode;

public interface ErrorCodeConstants {
    // ========== 参数配置 1_001_000_001 ==========
    ErrorCode DEVICE_NOT_EXISTS = new ErrorCode(1_001_000_001, "IoT设备不存在");

    // ========== IoT 产品 TODO 补充编号 ==========
    ErrorCode PRODUCT_NOT_EXISTS = new ErrorCode(1_001_000_002, "IoT 产品不存在");

    // ========== 设备相关 TODO 补充编号 ==========
    ErrorCode DEVICE_GROUP_NOT_EXISTS = new ErrorCode(1_001_001_001, "设备分组不存在");
    ErrorCode DEVICE_PORT_RANGE_INVALID= new ErrorCode(1_001_001_002, "无效的端口范围");

    // ========== 产品分类 TODO 补充编号 ==========
    ErrorCode PRODUCT_CATEGORY_NOT_EXISTS = new ErrorCode(1_001_000_004, "产品分类不存在");
    ErrorCode PRODUCT_CATEGORY_DELETE_WITH_CHILDREN = new ErrorCode(1_001_000_005, "传入的数据不完整，请重置表单后尝试删除！");
    // ========== 物模型功能 TODO 补充编号 ==========
    ErrorCode THING_MODEL_NOT_EXISTS = new ErrorCode(1_001_000_005, "物模型功能不存在");

    // ========== 设备日志 TODO 补充编号 ==========
    ErrorCode DEVICE_LOG_NOT_EXISTS = new ErrorCode(1_001_000_006, "设备日志不存在");

    // ========== 插件配置 TODO 补充编号 ==========
    ErrorCode PLUGIN_CONFIG_NOT_EXISTS = new ErrorCode(1_001_000_007, "插件配置不存在");

    ErrorCode PLUGIN_INSTALL_FAILED = new ErrorCode(1_001_000_008, "插件安装失败");

    ErrorCode PLUGIN_STATUS_INVALID = new ErrorCode(1_001_000_009, "插件状态无效");

    ErrorCode PLUGIN_START_FAILED = new ErrorCode(1_001_000_010, "插件启动失败");

    ErrorCode PLUGIN_STOP_FAILED = new ErrorCode(1_050_006_011, "插件停止失败");

    // ========== 插件实例 TODO 补充编号 ==========
    ErrorCode PLUGIN_INSTANCE_NOT_EXISTS = new ErrorCode(1_050_006_012, "插件实例不存在");


    // ========== 产品物模型 ============
    ErrorCode THING_MODEL_EXISTS_BY_PRODUCT_KEY = new ErrorCode(1_001_000_014, "ProductKey 对应的产品物模型已存在");
    ErrorCode THING_MODEL_IDENTIFIER_EXISTS = new ErrorCode(1_001_000_015, "存在重复的功能标识符。");
    ErrorCode THING_MODEL_NAME_EXISTS = new ErrorCode(1_001_000_016, "存在重复的功能名称。");
    ErrorCode THING_MODEL_IDENTIFIER_INVALID = new ErrorCode(1_001_000_017, "产品物模型标识无效");
    ErrorCode PRODUCT_STATUS_NOT_ALLOW_THING_MODEL = new ErrorCode(1_001_000_018, "产品状是发布状态，不允许操作物模型");


    // ========== 协议分类 TODO 补充编号 ==========
    ErrorCode PROTOCOL_CATEGORY_NOT_EXISTS = new ErrorCode(1_001_010_019, "协议分类不存在");
    ErrorCode PROTOCOL_DEFINITION_NOT_EXISTS = new ErrorCode(1_001_010_020, "协议定义不存在");
    ErrorCode PROTOCOL_INSTANCE_NOT_EXISTS = new ErrorCode(1_001_010_021, "协议运行实例表 - 支持平台级和租户级实例，具备并发控制和端口冲突防护不存在");

    // ========== 节点信息 TODO 补充编号 ==========
    ErrorCode EDGE_NODE_NOT_EXISTS = new ErrorCode(1_001_011_001, "节点信息不存在");


    // TODO 待办：请将下面的错误码复制到 dfy-module-iot-api 模块的 ErrorCodeConstants 类中。注意，请给“TODO 补充编号”设置一个错误码编号！！！
// ========== 协议解析器配置表 - 支持动态协议解析 TODO 补充编号 ==========
    ErrorCode PROTOCOL_PARSER_NOT_EXISTS = new ErrorCode( 1_001_012_001, "协议解析器配置表 - 支持动态协议解析不存在");
}
