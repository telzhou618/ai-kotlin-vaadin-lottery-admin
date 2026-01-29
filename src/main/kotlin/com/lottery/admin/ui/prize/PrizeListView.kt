package com.lottery.admin.ui.prize

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.entity.Activity
import com.lottery.admin.entity.Prize
import com.lottery.admin.service.PrizeService
import com.lottery.admin.ui.MainLayout
import com.lottery.admin.ui.component.ConfirmDialogUtil
import com.lottery.admin.ui.component.GridStyleUtil
import com.lottery.admin.ui.component.PaginationBar
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.icon.VaadinIcon
import com.vaadin.flow.component.notification.Notification
import com.vaadin.flow.component.notification.NotificationVariant
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.select.Select
import com.vaadin.flow.component.textfield.TextField
import com.vaadin.flow.data.renderer.ComponentRenderer
import com.vaadin.flow.router.*
import jakarta.annotation.security.PermitAll

@Route("prizes", layout = MainLayout::class)
@PageTitle("奖品管理")
@PermitAll
class PrizeListView(
    private val prizeService: PrizeService,
    private val activityService: com.lottery.admin.service.ActivityService
) : KComposite(), HasUrlParameter<Long> {

    private lateinit var grid: Grid<Prize>
    private var currentPage = 1
    private val pageSize = 10
    private lateinit var paginationBar: PaginationBar
    private var searchActivityId: Long? = null
    private var searchKeyword: String? = null
    private lateinit var activitySelect: Select<Activity>
    private lateinit var searchField: TextField

    private val root = ui {
        verticalLayout {
            setSizeFull()

            h2("奖品列表")

            // 工具栏：左边查询条件，右边新增按钮
            horizontalLayout {
                setWidthFull()
                justifyContentMode = FlexComponent.JustifyContentMode.BETWEEN
                alignItems = FlexComponent.Alignment.CENTER

                // 左侧：查询条件
                horizontalLayout {
                    isSpacing = true
                    alignItems = FlexComponent.Alignment.CENTER

                    activitySelect = select<com.lottery.admin.entity.Activity> {
                        placeholder = "选择活动"
                        width = "200px"
                        setItemLabelGenerator { "${it.actName} (ID: ${it.id})" }
                        setItems(activityService.list())
                        addValueChangeListener {
                            searchActivityId = it.value?.id
                        }
                    }

                    searchField = textField {
                        placeholder = "按奖品名称搜索"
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
                            activitySelect.clear()
                            searchField.clear()
                            searchActivityId = null
                            searchKeyword = null
                            currentPage = 1
                            paginationBar.resetToFirstPage()
                            loadData()
                        }
                    }
                }

                // 右侧：新增按钮
                button("新增奖品") {
                    addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS)
                    icon = VaadinIcon.PLUS.create()
                    onLeftClick { openFormDialog(null) }
                }
            }

            // 列表
            grid = grid {
                GridStyleUtil.applyStandardStyle(this)

                addColumn { it.id }.setHeader("ID").setAutoWidth(true).setFlexGrow(0)
                addColumn { it.activityId }.setHeader("活动ID").setAutoWidth(true).setFlexGrow(0)
                addColumn { it.name }.setHeader("奖品名称").setAutoWidth(true)
                addColumn { it.quantity }.setHeader("总数量").setAutoWidth(true).setFlexGrow(0)
                addColumn { it.remaining }.setHeader("剩余数量").setAutoWidth(true).setFlexGrow(0)
                addColumn { String.format("%.2f%%", it.probability.toDouble() * 100) }
                    .setHeader("中奖概率").setAutoWidth(true).setFlexGrow(0)

                addColumn(ComponentRenderer<com.vaadin.flow.component.html.Div, Prize> { prize ->
                    com.vaadin.flow.component.html.Div().apply {
                        addClassName("action-buttons")
                        button("编辑") {
                            addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY)
                            icon = VaadinIcon.EDIT.create()
                            onLeftClick { openFormDialog(prize) }
                        }
                        button("删除") {
                            addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR)
                            icon = VaadinIcon.TRASH.create()
                            onLeftClick {
                                ConfirmDialogUtil.showDeleteConfirm(prize.name) {
                                    deletePrize(prize)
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

    /**
     * 处理 URL 参数，支持从活动管理跳转并自动筛选
     */
    override fun setParameter(event: BeforeEvent, @OptionalParameter activityId: Long?) {
        activityId?.let {
            searchActivityId = it
            // 设置活动选择器的值
            val activity = activityService.getById(it)
            activity?.let { act ->
                activitySelect.value = act
            }
            // 重新加载数据
            currentPage = 1
            paginationBar.resetToFirstPage()
            loadData()
        }
    }

    private fun loadData() {
        val page = prizeService.getPage(currentPage, pageSize, searchActivityId, searchKeyword)
        grid.setItems(page.records)
        paginationBar.updatePagination(page.current.toInt(), page.total, page.pages)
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
