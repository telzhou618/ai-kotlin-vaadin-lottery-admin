package com.lottery.admin.service

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl
import com.lottery.admin.entity.WinningRecord
import com.lottery.admin.mapper.WinningRecordMapper
import org.springframework.stereotype.Service

@Service
class WinningRecordService : ServiceImpl<WinningRecordMapper, WinningRecord>() {
    
    fun getPage(
        pageNum: Int,
        pageSize: Int,
        activityId: Long?,
        prizeId: Long?,
        userIdentifier: String?
    ): Page<WinningRecord> {
        val page = Page<WinningRecord>(pageNum.toLong(), pageSize.toLong())
        val query = QueryWrapper<WinningRecord>()
        
        activityId?.let { query.eq("activity_id", it) }
        prizeId?.let { query.eq("prize_id", it) }
        if (!userIdentifier.isNullOrBlank()) {
            query.like("user_identifier", userIdentifier)
        }
        
        query.orderByDesc("drawn_at")
        return page(page, query)
    }
    
    fun countTodayRecords(): Long = baseMapper.countTodayRecords()
    
    fun getRecentRecords(limit: Int): List<WinningRecord> {
        val page = Page<WinningRecord>(1, limit.toLong())
        val query = QueryWrapper<WinningRecord>()
        query.orderByDesc("drawn_at")
        return page(page, query).records
    }
    
    /**
     * 获取所有符合条件的记录（用于导出）
     */
    fun getAllRecords(
        activityId: Long?,
        prizeId: Long?,
        userIdentifier: String?
    ): List<WinningRecord> {
        val query = QueryWrapper<WinningRecord>()
        
        activityId?.let { query.eq("activity_id", it) }
        prizeId?.let { query.eq("prize_id", it) }
        if (!userIdentifier.isNullOrBlank()) {
            query.like("user_identifier", userIdentifier)
        }
        
        query.orderByDesc("drawn_at")
        return list(query)
    }
}
