package com.lottery.admin.dto

import com.alibaba.excel.annotation.ExcelProperty
import com.alibaba.excel.annotation.write.style.ColumnWidth
import com.alibaba.excel.annotation.write.style.ContentRowHeight
import com.alibaba.excel.annotation.write.style.HeadRowHeight

/**
 * 中奖记录导出 DTO
 */
@HeadRowHeight(20)
@ContentRowHeight(18)
data class WinningRecordExportDto(
    
    @ExcelProperty("记录ID")
    @ColumnWidth(15)
    val id: Long,
    
    @ExcelProperty("活动ID")
    @ColumnWidth(15)
    val activityId: Long,
    
    @ExcelProperty("奖品ID")
    @ColumnWidth(15)
    val prizeId: Long,
    
    @ExcelProperty("用户标识")
    @ColumnWidth(20)
    val userIdentifier: String,
    
    @ExcelProperty("状态")
    @ColumnWidth(15)
    val status: String,
    
    @ExcelProperty("中奖时间")
    @ColumnWidth(20)
    val drawnAt: String
)
