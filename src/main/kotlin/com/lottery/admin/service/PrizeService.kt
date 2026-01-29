package com.lottery.admin.service

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl
import com.lottery.admin.entity.Prize
import com.lottery.admin.mapper.PrizeMapper
import org.springframework.stereotype.Service

@Service
class PrizeService : ServiceImpl<PrizeMapper, Prize>() {
    
    fun getPage(pageNum: Int, pageSize: Int, activityId: Long?, keyword: String?): Page<Prize> {
        val page = Page<Prize>(pageNum.toLong(), pageSize.toLong())
        val query = QueryWrapper<Prize>()
        
        activityId?.let { query.eq("activity_id", it) }
        if (!keyword.isNullOrBlank()) {
            query.like("name", keyword)
        }
        
        return page(page, query)
    }
}
