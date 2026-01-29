package com.lottery.admin.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import java.time.LocalDateTime

@TableName("lottery_activity")
data class Activity(
    @TableId(type = IdType.AUTO)
    var id: Long? = null,
    var actName: String = "",
    var actDesc: String = "",
    var startTime: LocalDateTime = LocalDateTime.now(),
    var endTime: LocalDateTime = LocalDateTime.now().plusDays(7),
    var status: Int = 0, // 0-未开始,1-进行中,2-已结束
    var createdAt: LocalDateTime? = null
) {
    fun getStatusText(): String = when (status) {
        0 -> "未开始"
        1 -> "进行中"
        2 -> "已结束"
        else -> "未知"
    }
}
