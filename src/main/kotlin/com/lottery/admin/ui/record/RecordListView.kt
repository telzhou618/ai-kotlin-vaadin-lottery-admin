package com.lottery.admin.ui.record

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.entity.WinningRecord
import com.lottery.admin.service.WinningRecordService
import com.lottery.admin.ui.MainLayout
import com.vaadin.flow.component.button.Button
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.html.Span
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.textfield.IntegerField
import com.vaadin.flow.router.PageTitle
import com.vaadin.flow.router.Route
import jakarta.annotation.security.PermitAll

@Route("records", layout = MainLayout::class)
@PageTitle("中奖记录")
@PermitAll
class RecordListView(
    private val recordService: WinningRecordService
) : KComposite() {
    
    private lateinit var grid: Grid<WinningRecord>
    private var currentPage = 1
    private val pageSize = 20
    private var filterActivityId: Long? = null
    private var filterUserIdentifier: String? = null

    private var totalPages = 1L
    private var totalRecords = 0L

    private lateinit var pageInfoSpan: Span
    private lateinit var prevBtn: Button
    private lateinit var nextBtn: Button
    private lateinit var pageJumpField: IntegerField


    private val root = ui {
        verticalLayout {
            setSizeFull()
            
            h2("中奖记录")
            
            // 筛选条件
            horizontalLayout {
                setWidthFull()
                
                integerField("活动ID") {
                    placeholder = "输入活动ID筛选"
                    isClearButtonVisible = true
                    addValueChangeListener {
                        filterActivityId = it.value?.toLong()
                        currentPage = 1
                        loadData()
                    }
                }
                
                textField("用户标识") {
                    placeholder = "输入用户标识筛选"
                    isClearButtonVisible = true
                    addValueChangeListener {
                        filterUserIdentifier = it.value
                        currentPage = 1
                        loadData()
                    }
                }
            }
            
            // 列表
            grid = grid {
                setWidthFull()
                
                addColumn { it.id }.setHeader("记录ID").setAutoWidth(true)
                addColumn { it.activityId }.setHeader("活动ID").setAutoWidth(true)
                addColumn { it.prizeId }.setHeader("奖品ID").setAutoWidth(true)
                addColumn { it.userIdentifier }.setHeader("用户标识").setAutoWidth(true)
                addColumn { it.getStatusText() }.setHeader("状态").setAutoWidth(true)
                addColumn { it.drawnAt }.setHeader("中奖时间").setAutoWidth(true)
            }
            
            // 分页
            horizontalLayout {
                width = "100%"
                justifyContentMode = FlexComponent.JustifyContentMode.BETWEEN
                alignItems = FlexComponent.Alignment.CENTER

                // 左侧：统计信息
                pageInfoSpan = span {
                    text = "共 0 条，0 / 0 页"
                }

                // 右侧：分页操作
                horizontalLayout {
                    isSpacing = true
                    alignItems = FlexComponent.Alignment.CENTER

                    prevBtn = button("上一页") {
                        onLeftClick {
                            if (currentPage > 1) {
                                currentPage--
                                loadData()
                            }
                        }
                    }

                    span {
                        text = "第"
                    }

                    pageJumpField = integerField {
                        width = "80px"
                        min = 1
                        value = currentPage
                    }

                    span {
                        text = "页"
                    }

                    button("跳转") {
                        onLeftClick {
                            val target = pageJumpField.value ?: return@onLeftClick
                            if (target in 1..totalPages.toInt()) {
                                currentPage = target
                                loadData()
                            }
                        }
                    }

                    nextBtn = button("下一页") {
                        onLeftClick {
                            if (currentPage < totalPages) {
                                currentPage++
                                loadData()
                            }
                        }
                    }
                }
            }

        }
    }
    
    init {
        loadData()
    }

    private fun loadData() {
        val page = recordService.getPage(
            currentPage,
            pageSize,
            filterActivityId,
            null,
            filterUserIdentifier
        )

        grid.setItems(page.records)

        // 同步分页状态
        totalRecords = page.total
        totalPages = page.pages
        currentPage = page.current.toInt()

        pageInfoSpan.text = "共 $totalRecords 条，第 $currentPage / $totalPages 页"
        pageJumpField.value = currentPage

        prevBtn.isEnabled = currentPage > 1
        nextBtn.isEnabled = currentPage < totalPages
    }

}
