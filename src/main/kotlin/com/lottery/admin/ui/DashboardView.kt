package com.lottery.admin.ui

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.service.ActivityService
import com.lottery.admin.service.PrizeService
import com.lottery.admin.service.WinningRecordService
import com.vaadin.flow.component.html.Div
import com.vaadin.flow.component.html.H2
import com.vaadin.flow.component.html.Span
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.router.PageTitle
import com.vaadin.flow.router.Route
import com.vaadin.flow.theme.lumo.LumoUtility
import jakarta.annotation.security.PermitAll
import org.springframework.stereotype.Component

@Route("", layout = MainLayout::class)
@PageTitle("仪表盘")
@PermitAll
class DashboardView(
    private val activityService: ActivityService,
    private val prizeService: PrizeService,
    private val recordService: WinningRecordService
) : KComposite() {
    
    private val root = ui {
        verticalLayout {
            setSizeFull()
            
            h2("数据概览")
            
            // 统计卡片
            horizontalLayout {
                setWidthFull()
                
                add(statCard("活动总数", activityService.count().toString(), "primary"))
                add(statCard("奖品总数", prizeService.count().toString(), "success"))
                add(statCard("今日中奖", recordService.countTodayRecords().toString(), "error"))
            }
            
            // 最近中奖记录
            h2("最近中奖记录")
            
            val records = recordService.getRecentRecords(10)
            
            grid<com.lottery.admin.entity.WinningRecord> {
                setWidthFull()
                setItems(records)
                
                addColumn { it.id }.setHeader("记录ID").setAutoWidth(true)
                addColumn { it.activityId }.setHeader("活动ID").setAutoWidth(true)
                addColumn { it.prizeId }.setHeader("奖品ID").setAutoWidth(true)
                addColumn { it.userIdentifier }.setHeader("用户标识").setAutoWidth(true)
                addColumn { it.getStatusText() }.setHeader("状态").setAutoWidth(true)
                addColumn { it.drawnAt }.setHeader("中奖时间").setAutoWidth(true)
            }
        }
    }
    
    private fun statCard(title: String, value: String, theme: String): Div {
        return Div().apply {
            addClassName(LumoUtility.Background.CONTRAST_5)
            addClassName(LumoUtility.BorderRadius.LARGE)
            addClassName(LumoUtility.Padding.LARGE)
            style.set("flex", "1")
            
            add(com.vaadin.flow.component.orderedlayout.VerticalLayout().apply {
                isPadding = false
                isSpacing = false
                
                add(Span(title).apply {
                    addClassName(LumoUtility.FontSize.SMALL)
                    addClassName(LumoUtility.TextColor.SECONDARY)
                })
                
                add(Span(value).apply {
                    addClassName(LumoUtility.FontSize.XXXLARGE)
                    addClassName(LumoUtility.FontWeight.BOLD)
                })
            })
        }
    }
}
