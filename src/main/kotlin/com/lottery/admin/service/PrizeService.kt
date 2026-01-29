package com.lottery.admin.service

import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl
import com.lottery.admin.entity.Prize
import com.lottery.admin.mapper.PrizeMapper
import org.springframework.stereotype.Service

@Service
class PrizeService : ServiceImpl<PrizeMapper, Prize>() {
    
    fun getPage(pageNum: Int, pageSize: Int, activityId: Long?, keyword: String?): Page<Prize> {
        val page = Page<Prize>(pageNum.toLong(), pageSize.toLong())
        val query = lambdaQuery()
        
        activityId?.let { query.eq(Prize::activityId, it) }
        if (!keyword.isNullOrBlank()) {
            query.like(Prize::name, keyword)
        }
        
        return query.page(page)
    }
}
