package com.lottery.admin.ui.component

import com.vaadin.flow.component.button.Button
import com.vaadin.flow.component.html.Span
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.orderedlayout.HorizontalLayout
import com.vaadin.flow.component.textfield.IntegerField

/**
 * 通用分页组件
 */
class PaginationBar(
    private val onPageChange: (Int) -> Unit
) : HorizontalLayout() {
    
    private var currentPage = 1
    private var totalPages = 1L
    private var totalRecords = 0L
    
    private val pageInfoSpan: Span
    private val prevBtn: Button
    private val nextBtn: Button
    private val pageJumpField: IntegerField
    
    init {
        width = "100%"
        justifyContentMode = FlexComponent.JustifyContentMode.BETWEEN
        alignItems = FlexComponent.Alignment.CENTER
        
        // 左侧：统计信息
        pageInfoSpan = Span("共 0 条，第 0 / 0 页")
        add(pageInfoSpan)
        
        // 右侧：分页操作
        prevBtn = Button("上一页")
        nextBtn = Button("下一页")
        pageJumpField = IntegerField().apply {
            width = "80px"
            min = 1
            value = 1
        }
        
        prevBtn.addClickListener {
            if (currentPage > 1) {
                currentPage--
                onPageChange(currentPage)
            }
        }
        
        nextBtn.addClickListener {
            if (currentPage < totalPages) {
                currentPage++
                onPageChange(currentPage)
            }
        }
        
        val jumpBtn = Button("跳转")
        jumpBtn.addClickListener {
            val target = pageJumpField.value ?: return@addClickListener
            if (target in 1..totalPages.toInt()) {
                currentPage = target
                onPageChange(currentPage)
            }
        }
        
        val paginationControls = HorizontalLayout().apply {
            isSpacing = true
            alignItems = FlexComponent.Alignment.CENTER
            
            add(prevBtn)
            add(Span("第"))
            add(pageJumpField)
            add(Span("页"))
            add(jumpBtn)
            add(nextBtn)
        }
        add(paginationControls)
    }
    
    /**
     * 更新分页信息
     */
    fun updatePagination(current: Int, total: Long, pages: Long) {
        currentPage = current
        totalRecords = total
        totalPages = pages
        
        pageInfoSpan.text = "共 $totalRecords 条，第 $currentPage / $totalPages 页"
        pageJumpField.value = currentPage
        
        prevBtn.isEnabled = currentPage > 1
        nextBtn.isEnabled = currentPage < totalPages
    }
    
    /**
     * 重置到第一页
     */
    fun resetToFirstPage() {
        currentPage = 1
        pageJumpField.value = 1
    }
}
