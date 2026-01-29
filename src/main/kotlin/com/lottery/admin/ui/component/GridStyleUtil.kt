package com.lottery.admin.ui.component

import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.grid.GridVariant

/**
 * 表格样式工具类
 * 统一美化表格样式
 */
object GridStyleUtil {
    
    /**
     * 应用统一的表格样式
     */
    fun <T> applyStandardStyle(grid: Grid<T>) {
        grid.apply {

            // 公用的表格样式代码

            // 添加主题变体
//            addThemeVariants(
//                GridVariant.LUMO_ROW_STRIPES,      // 斑马纹
//                GridVariant.LUMO_COLUMN_BORDERS,   // 列边框
//                GridVariant.LUMO_WRAP_CELL_CONTENT // 单元格内容换行
//            )
            
            // 设置样式
            setWidthFull()
            
            // 添加自定义 CSS 类
//            addClassName("custom-grid")
            
            // 设置选择模式为单选（可选）
            setSelectionMode(Grid.SelectionMode.NONE)
        }
    }
}
