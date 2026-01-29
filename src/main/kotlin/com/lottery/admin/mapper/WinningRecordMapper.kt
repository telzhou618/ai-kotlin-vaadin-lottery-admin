package com.lottery.admin.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.lottery.admin.entity.WinningRecord
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Select

@Mapper
interface WinningRecordMapper : BaseMapper<WinningRecord> {
    
    @Select("SELECT COUNT(*) FROM lottery_winning_record WHERE DATE(drawn_at) = CURDATE()")
    fun countTodayRecords(): Long
}
