package cn.iocoder.dfy.module.report.framework.jmreport.core.service

import com.alibaba.fastjson.JSONObject
import org.jeecg.modules.drag.service.IOnlDragExternalService
import org.jeecg.modules.drag.vo.DragDictModel
import org.jeecg.modules.drag.vo.DragLogDTO
import org.springframework.stereotype.Component

/**
 * [IOnlDragExternalService] 实现类，提供积木仪表盘的查询等功能
 * @author LWC
 * @date 2023-11-22
 */
@Component
class JimuDragExternalServiceImpl : IOnlDragExternalService {

    // ========== DictItem 相关 ==========

    /**
     * 获取多个字典项
     *
     * @param codeList 字典编码列表
     * @param tableDictList 表字典列表
     * @return 字典项映射
     */
    override fun getManyDictItems(codeList: List<String>, tableDictList: List<JSONObject>): Map<String, List<DragDictModel>> {
        return super.getManyDictItems(codeList, tableDictList)
    }

    /**
     * 获取字典项
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    override fun getDictItems(dictCode: String): List<DragDictModel> {
        return super.getDictItems(dictCode)
    }

    /**
     * 获取表字典项
     *
     * @param dictTable 字典表名
     * @param dictText 字典文本字段
     * @param dictCode 字典编码字段
     * @return 字典项列表
     */
    override fun getTableDictItems(dictTable: String, dictText: String, dictCode: String): List<DragDictModel> {
        return super.getTableDictItems(dictTable, dictText, dictCode)
    }

    /**
     * 获取分类树字典项
     *
     * @param ids ID列表
     * @return 字典项列表
     */
    override fun getCategoryTreeDictItems(ids: List<String>): List<DragDictModel> {
        return super.getCategoryTreeDictItems(ids)
    }

    /**
     * 获取用户字典项
     *
     * @param ids 用户ID列表
     * @return 字典项列表
     */
    override fun getUserDictItems(ids: List<String>): List<DragDictModel> {
        return super.getUserDictItems(ids)
    }

    /**
     * 获取部门字典项
     *
     * @param ids 部门ID列表
     * @return 字典项列表
     */
    override fun getDeptsDictItems(ids: List<String>): List<DragDictModel> {
        return super.getDeptsDictItems(ids)
    }

    // ========== Log 相关 ==========

    /**
     * 添加日志
     *
     * @param dto 日志数据传输对象
     */
    override fun addLog(dto: DragLogDTO) {
        super.addLog(dto)
    }

    /**
     * 添加日志
     *
     * @param logMsg 日志消息
     * @param logType 日志类型
     * @param operateType 操作类型
     */
    override fun addLog(logMsg: String, logType: Int, operateType: Int) {
        super.addLog(logMsg, logType, operateType)
    }
}