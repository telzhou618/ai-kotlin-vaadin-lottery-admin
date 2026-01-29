package com.lottery.admin.service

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
            lambdaQuery()
                .like(Activity::actName, keyword)
                .page(page)
        }
    }
}
