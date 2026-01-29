package com.lottery.admin.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import java.time.LocalDateTime

@TableName("lottery_winning_record")
data class WinningRecord(
    @TableId(type = IdType.AUTO)
    var id: Long? = null,
    var activityId: Long = 0,
    var prizeId: Long = 0,
    var userIdentifier: String = "",
    var status: Int = 0, // 0-待发放,1-已发放,2-已失效
    var drawnAt: LocalDateTime? = null
) {
    fun getStatusText(): String = when (status) {
        0 -> "待发放"
        1 -> "已发放"
        2 -> "已失效"
        else -> "未知"
    }
}
