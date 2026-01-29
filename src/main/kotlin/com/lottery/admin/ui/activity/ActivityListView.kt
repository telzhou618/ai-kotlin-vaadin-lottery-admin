package com.lottery.admin.ui.activity

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.entity.Activity
import com.lottery.admin.service.ActivityService
import com.lottery.admin.ui.MainLayout
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.confirmdialog.ConfirmDialog
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.icon.VaadinIcon
import com.vaadin.flow.component.notification.Notification
import com.vaadin.flow.component.notification.NotificationVariant
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.data.renderer.ComponentRenderer
import com.vaadin.flow.router.PageTitle
import com.vaadin.flow.router.Route
import jakarta.annotation.security.PermitAll

@Route("activities", layout = MainLayout::class)
@PageTitle("活动管理")
@PermitAll
class ActivityListView(
    private val activityService: ActivityService
) : KComposite() {
    
    private lateinit var grid: Grid<Activity>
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
                
                h2("活动列表")
                
                button("新增活动") {
                    addThemeVariants(ButtonVariant.LUMO_PRIMARY)
                    icon = VaadinIcon.PLUS.create()
                    onLeftClick { openFormDialog(null) }
                }
            }
            
            // 列表
            grid = grid {
                setWidthFull()
                
                addColumn { it.id }.setHeader("ID").setAutoWidth(true)
                addColumn { it.actName }.setHeader("活动名称").setAutoWidth(true)
                addColumn { it.actDesc }.setHeader("活动描述").setFlexGrow(1)
                addColumn { it.startTime }.setHeader("开始时间").setAutoWidth(true)
                addColumn { it.endTime }.setHeader("结束时间").setAutoWidth(true)
                addColumn { it.getStatusText() }.setHeader("状态").setAutoWidth(true)
                
                addColumn(ComponentRenderer<com.vaadin.flow.component.html.Div, Activity> { activity ->
                    com.vaadin.flow.component.html.Div().apply {
                        button("编辑") {
                            addThemeVariants(ButtonVariant.LUMO_SMALL)
                            onLeftClick { openFormDialog(activity) }
                        }
                        button("删除") {
                            addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR)
                            onLeftClick {
                                confirmDelete(activity)
                            }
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
        val page = activityService.getPage(currentPage, pageSize, null)
        grid.setItems(page.records)
    }
    
    private fun openFormDialog(activity: Activity?) {
        val dialog = ActivityFormView(activityService, activity) {
            loadData()
        }
        dialog.open()
    }
    
    private fun deleteActivity(activity: Activity) {
        activityService.removeById(activity.id)
        Notification.show("删除成功", 3000, Notification.Position.TOP_CENTER)
            .addThemeVariants(NotificationVariant.LUMO_SUCCESS)
        loadData()
    }
    private fun confirmDelete(activity: Activity) {
        ConfirmDialog().apply {
            setHeader("删除确认")
            setText("确定要删除活动「${activity.actName}」吗？删除后不可恢复。")

            setCancelable(true)
            setCancelText("取消")

            setConfirmText("确认删除")
            setConfirmButtonTheme("error primary")

            addConfirmListener {
                deleteActivity(activity)
            }

            open()
        }
    }

}
