package com.lottery.admin.ui.record

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.dto.WinningRecordExportDto
import com.lottery.admin.entity.WinningRecord
import com.lottery.admin.service.WinningRecordService
import com.lottery.admin.ui.MainLayout
import com.lottery.admin.ui.component.GridStyleUtil
import com.lottery.admin.ui.component.PaginationBar
import com.lottery.admin.util.ExcelExportUtil
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.html.Span
import com.vaadin.flow.component.notification.Notification
import com.vaadin.flow.component.notification.NotificationVariant
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.data.renderer.ComponentRenderer
import com.vaadin.flow.router.PageTitle
import com.vaadin.flow.router.Route
import jakarta.annotation.security.PermitAll
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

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
    private lateinit var paginationBar: PaginationBar

    companion object {
        private val TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
    }


    private val root = ui {
        verticalLayout {
            setSizeFull()

            h2("中奖记录")

            // 筛选条件和导出按钮
            horizontalLayout {
                setWidthFull()
                justifyContentMode = FlexComponent.JustifyContentMode.BETWEEN
                alignItems = FlexComponent.Alignment.BASELINE

                // 左侧：筛选条件
                horizontalLayout {
                    isSpacing = true
                    alignItems = FlexComponent.Alignment.CENTER

                    integerField("活动ID") {
                        placeholder = "输入活动ID筛选"
                        width = "200px"
                        isClearButtonVisible = true
                        addValueChangeListener {
                            filterActivityId = it.value?.toLong()
                            currentPage = 1
                            loadData()
                        }
                    }

                    textField("用户标识") {
                        placeholder = "输入用户标识筛选"
                        width = "200px"
                        isClearButtonVisible = true
                        addValueChangeListener {
                            filterUserIdentifier = it.value
                            currentPage = 1
                            loadData()
                        }
                    }
                }

                // 右侧：导出按钮
                button("导出 Excel") {
                    addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY)
                    icon = com.vaadin.flow.component.icon.VaadinIcon.DOWNLOAD.create()
                    onLeftClick { exportToExcel() }
                }
            }

            // 列表
            grid = grid {
                GridStyleUtil.applyStandardStyle(this)

                addColumn { it.id }.setHeader("记录ID").setAutoWidth(true).setFlexGrow(0)
                addColumn { it.activityId }.setHeader("活动ID").setAutoWidth(true).setFlexGrow(0)
                addColumn { it.prizeId }.setHeader("奖品ID").setAutoWidth(true).setFlexGrow(0)
                addColumn { it.userIdentifier }.setHeader("用户标识").setAutoWidth(true)

                // 状态列使用徽章样式
                addColumn(ComponentRenderer<Span, WinningRecord> { record ->
                    Span(record.getStatusText()).apply {
                        addClassName("status-badge")
                        addClassName(
                            when (record.status) {
                                0 -> "pending"
                                1 -> "completed"
                                2 -> "cancelled"
                                else -> "inactive"
                            }
                        )
                    }
                }).setHeader("状态").setAutoWidth(true).setFlexGrow(0)

                addColumn { it.drawnAt }.setHeader("中奖时间").setAutoWidth(true)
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
        val page = recordService.getPage(
            currentPage,
            pageSize,
            filterActivityId,
            null,
            filterUserIdentifier
        )

        grid.setItems(page.records)
        paginationBar.updatePagination(page.current.toInt(), page.total, page.pages)
    }

    /**
     * 导出 Excel
     */
    private fun exportToExcel() {
        runCatching {
            // 获取数据
            val records = recordService.getAllRecords(filterActivityId, null, filterUserIdentifier)

            // 验证数据
            if (records.isEmpty()) {
                showNotification("没有数据可导出", NotificationVariant.LUMO_WARNING)
                return
            }

            // 转换并导出
            val exportData = records.map { it.toExportDto() }
            val filename = "中奖记录_${LocalDateTime.now().format(TIMESTAMP_FORMATTER)}"

            ExcelExportUtil.exportExcel(filename, WinningRecordExportDto::class.java, exportData)
            showNotification("导出成功，共 ${records.size} 条记录", NotificationVariant.LUMO_SUCCESS)

        }.onFailure { e ->
            showNotification("导出失败：${e.message}", NotificationVariant.LUMO_ERROR, 5000)
        }
    }

    /**
     * 显示通知
     */
    private fun showNotification(
        message: String,
        variant: NotificationVariant,
        duration: Int = 3000
    ) {
        Notification.show(message, duration, Notification.Position.TOP_CENTER)
            .addThemeVariants(variant)
    }

    /**
     * WinningRecord 转换为导出 DTO
     */
    private fun WinningRecord.toExportDto() = WinningRecordExportDto(
        id = id ?: 0L,
        activityId = activityId,
        prizeId = prizeId,
        userIdentifier = userIdentifier,
        status = getStatusText(),
        drawnAt = drawnAt.toString()
    )

}
