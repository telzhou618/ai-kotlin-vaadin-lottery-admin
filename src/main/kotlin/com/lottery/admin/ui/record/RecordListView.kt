package com.lottery.admin.ui.record

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.entity.WinningRecord
import com.lottery.admin.service.WinningRecordService
import com.lottery.admin.ui.MainLayout
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.orderedlayout.FlexComponent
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
                button("上一页") {
                    isEnabled = currentPage > 1
                    onLeftClick {
                        if (currentPage > 1) {
                            currentPage--
                            loadData()
                        }
                    }
                }
                
                span("第 $currentPage 页")
                
                button("下一页") {
                    onLeftClick {
                        currentPage++
                        loadData()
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
    }
}
