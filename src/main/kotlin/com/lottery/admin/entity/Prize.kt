package com.lottery.admin.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import java.math.BigDecimal
import java.time.LocalDateTime

@TableName("lottery_prize")
data class Prize(
    @TableId(type = IdType.AUTO)
    var id: Long? = null,
    var activityId: Long = 0,
    var name: String = "",
    var quantity: Int = 0,
    var remaining: Int = 0,
    var probability: BigDecimal = BigDecimal.ZERO,
    var createdAt: LocalDateTime? = null
)
