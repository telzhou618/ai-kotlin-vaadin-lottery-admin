package com.lottery.admin.ui.activity

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.entity.Activity
import com.lottery.admin.service.ActivityService
import com.lottery.admin.ui.MainLayout
import com.lottery.admin.ui.component.ConfirmDialogUtil
import com.lottery.admin.ui.component.GridStyleUtil
import com.lottery.admin.ui.component.PaginationBar
import com.vaadin.flow.component.UI
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.html.Anchor
import com.vaadin.flow.component.html.Span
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
    private lateinit var paginationBar: PaginationBar
    private var searchKeyword: String? = null
    private lateinit var searchField: com.vaadin.flow.component.textfield.TextField
    
    private val root = ui {
        verticalLayout {
            setSizeFull()
            
            h2("活动列表")
            
            // 工具栏：左边查询条件，右边新增按钮
            horizontalLayout {
                setWidthFull()
                justifyContentMode = FlexComponent.JustifyContentMode.BETWEEN
                alignItems = FlexComponent.Alignment.CENTER
                
                // 左侧：查询条件
                horizontalLayout {
                    isSpacing = true
                    alignItems = FlexComponent.Alignment.CENTER
                    
                    searchField = textField {
                        placeholder = "按ID或名称搜索"
                        width = "200px"
                        isClearButtonVisible = true
                        addValueChangeListener {
                            searchKeyword = it.value?.trim()?.takeIf { s -> s.isNotEmpty() }
                        }
                    }
                    
                    button("搜索") {
                        addThemeVariants(ButtonVariant.LUMO_PRIMARY)
                        icon = VaadinIcon.SEARCH.create()
                        onLeftClick {
                            currentPage = 1
                            paginationBar.resetToFirstPage()
                            loadData()
                        }
                    }
                    
                    button("重置") {
                        icon = VaadinIcon.REFRESH.create()
                        onLeftClick {
                            searchField.clear()
                            searchKeyword = null
                            currentPage = 1
                            paginationBar.resetToFirstPage()
                            loadData()
                        }
                    }
                }
                
                // 右侧：新增按钮
                button("新增活动") {
                    addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS)
                    icon = VaadinIcon.PLUS.create()
                    onLeftClick { openFormDialog(null) }
                }
            }
            
            // 列表
            grid = grid {
                GridStyleUtil.applyStandardStyle(this)
                
                addColumn { it.id }.setHeader("ID").setAutoWidth(true).setFlexGrow(0)
                addColumn { it.actName }.setHeader("活动名称").setAutoWidth(true)
                addColumn { it.actDesc }.setHeader("活动描述").setFlexGrow(1)
                addColumn { it.startTime }.setHeader("开始时间").setAutoWidth(true)
                addColumn { it.endTime }.setHeader("结束时间").setAutoWidth(true)
                
                // 状态列使用徽章样式
                addColumn(ComponentRenderer<Span, Activity> { activity ->
                    Span(activity.getStatusText()).apply {
                        addClassName("status-badge")
                        addClassName(if (activity.status == 1) "active" else "inactive")
                    }
                }).setHeader("状态").setAutoWidth(true).setFlexGrow(0)
                
                addColumn(ComponentRenderer<com.vaadin.flow.component.html.Div, Activity> { activity ->
                    com.vaadin.flow.component.html.Div().apply {
                        addClassName("action-buttons")
                        
                        button("查看奖品") {
                            addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST)
                            icon = VaadinIcon.GIFT.create()
                            onLeftClick {
                                UI.getCurrent().navigate("prizes/${activity.id}")
                            }
                        }
                        
                        button("编辑") {
                            addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY)
                            icon = VaadinIcon.EDIT.create()
                            onLeftClick { openFormDialog(activity) }
                        }
                        button("删除") {
                            addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR)
                            icon = VaadinIcon.TRASH.create()
                            onLeftClick {
                                ConfirmDialogUtil.showDeleteConfirm(activity.actName) {
                                    deleteActivity(activity)
                                }
                            }
                        }

                    }
                }).setHeader("操作").setAutoWidth(true).setFlexGrow(0)
            }
            
            // 分页
            paginationBar = PaginationBar { page ->
                currentPage = page
                loadData()
            }
            add(paginationBar)
        }
    }
    
    init {
        loadData()
    }
    
    private fun loadData() {
        val page = activityService.getPage(currentPage, pageSize, searchKeyword)
        grid.setItems(page.records)
        paginationBar.updatePagination(page.current.toInt(), page.total, page.pages)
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

}
