package com.lottery.admin.ui.prize

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.entity.Prize
import com.lottery.admin.service.PrizeService
import com.lottery.admin.ui.MainLayout
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.icon.VaadinIcon
import com.vaadin.flow.component.notification.Notification
import com.vaadin.flow.component.notification.NotificationVariant
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.data.renderer.ComponentRenderer
import com.vaadin.flow.router.PageTitle
import com.vaadin.flow.router.Route
import jakarta.annotation.security.PermitAll

@Route("prizes", layout = MainLayout::class)
@PageTitle("奖品管理")
@PermitAll
class PrizeListView(
    private val prizeService: PrizeService,
    private val activityService: com.lottery.admin.service.ActivityService
) : KComposite() {
    
    private lateinit var grid: Grid<Prize>
    private var currentPage = 1
    private val pageSize = 10
    
    private val root = ui {
        verticalLayout {
            setSizeFull()
            
            // 工具栏
            horizontalLayout {
                setWidthFull()
                justifyContentMode = FlexComponent.JustifyContentMode.BETWEEN
                alignItems = FlexComponent.Alignment.CENTER
                
                h2("奖品列表")
                
                button("新增奖品") {
                    addThemeVariants(ButtonVariant.LUMO_PRIMARY)
                    icon = VaadinIcon.PLUS.create()
                    onLeftClick { openFormDialog(null) }
                }
            }
            
            // 列表
            grid = grid {
                setWidthFull()
                
                addColumn { it.id }.setHeader("ID").setAutoWidth(true)
                addColumn { it.activityId }.setHeader("活动ID").setAutoWidth(true)
                addColumn { it.name }.setHeader("奖品名称").setAutoWidth(true)
                addColumn { it.quantity }.setHeader("总数量").setAutoWidth(true)
                addColumn { it.remaining }.setHeader("剩余数量").setAutoWidth(true)
                addColumn { "${(it.probability.toDouble() * 100)}%" }.setHeader("中奖概率").setAutoWidth(true)
                
                addColumn(ComponentRenderer<com.vaadin.flow.component.html.Div, Prize> { prize ->
                    com.vaadin.flow.component.html.Div().apply {
                        button("编辑") {
                            addThemeVariants(ButtonVariant.LUMO_SMALL)
                            onLeftClick { openFormDialog(prize) }
                        }
                        button("删除") {
                            addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR)
                            onLeftClick { deletePrize(prize) }
                        }
                    }
                }).setHeader("操作").setAutoWidth(true)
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
        val page = prizeService.getPage(currentPage, pageSize, null, null)
        grid.setItems(page.records)
    }
    
    private fun openFormDialog(prize: Prize?) {
        val dialog = PrizeFormView(prizeService, activityService, prize) {
            loadData()
        }
        dialog.open()
    }
    
    private fun deletePrize(prize: Prize) {
        prizeService.removeById(prize.id)
        Notification.show("删除成功", 3000, Notification.Position.TOP_CENTER)
            .addThemeVariants(NotificationVariant.LUMO_SUCCESS)
        loadData()
    }
}
