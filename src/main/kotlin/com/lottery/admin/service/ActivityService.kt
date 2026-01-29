package com.lottery.admin.service

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl
import com.lottery.admin.entity.Activity
import com.lottery.admin.mapper.ActivityMapper
import org.springframework.stereotype.Service

@Service
class ActivityService : ServiceImpl<ActivityMapper, Activity>() {
    
    fun getPage(pageNum: Int, pageSize: Int, keyword: String?): Page<Activity> {
        val page = Page<Activity>(pageNum.toLong(), pageSize.toLong())
        return if (keyword.isNullOrBlank()) {
            page(page)
        } else {
            val query = QueryWrapper<Activity>()
            // 尝试按 ID 搜索
            val id = keyword.toLongOrNull()
            if (id != null) {
                query.eq("id", id)
            } else {
                // 按名称模糊搜索
                query.like("act_name", keyword)
            }
            page(page, query)
        }
    }
}
