package com.lottery.admin.ui

import com.lottery.admin.ui.activity.ActivityListView
import com.lottery.admin.ui.prize.PrizeListView
import com.lottery.admin.ui.record.RecordListView
import com.vaadin.flow.component.applayout.AppLayout
import com.vaadin.flow.component.applayout.DrawerToggle
import com.vaadin.flow.component.html.Div
import com.vaadin.flow.component.html.H1
import com.vaadin.flow.component.html.Span
import com.vaadin.flow.component.icon.VaadinIcon
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.orderedlayout.HorizontalLayout
import com.vaadin.flow.component.orderedlayout.VerticalLayout
import com.vaadin.flow.component.sidenav.SideNav
import com.vaadin.flow.component.sidenav.SideNavItem
import com.vaadin.flow.theme.lumo.LumoUtility

class MainLayout : AppLayout() {

    init {
        primarySection = Section.DRAWER

        val appTitle = H1("抽奖管理后台").apply {
            addClassName(LumoUtility.FontSize.LARGE)
            addClassName(LumoUtility.Margin.NONE)
        }

        val header = HorizontalLayout().apply {
            setWidthFull()
            addClassName(LumoUtility.Padding.Vertical.NONE)
            addClassName(LumoUtility.Padding.Horizontal.MEDIUM)
            element.style.set("border-bottom", "1px solid var(--lumo-contrast-10pct)")

            add(DrawerToggle())
            add(appTitle)

            alignItems = FlexComponent.Alignment.CENTER
        }
        addToNavbar(true, header)

        val drawerBrand = HorizontalLayout().apply {
            setWidthFull()
            element.style.set("padding", "var(--lumo-space-m)")
            element.style.set("border-bottom", "1px solid var(--lumo-contrast-10pct)")
            element.style.set("gap", "var(--lumo-space-s)")

            val logo = VaadinIcon.TROPHY.create().apply {
                element.style.set("color", "var(--lumo-primary-text-color)")
                element.style.set("width", "22px")
                element.style.set("height", "22px")
            }

            val texts = VerticalLayout().apply {
                isPadding = false
                isSpacing = false
                element.style.set("line-height", "1.1")

                add(Span("抽奖后台").apply {
                    element.style.set("font-weight", "600")
                })
                add(Span("Lottery Admin").apply {
                    addClassName(LumoUtility.TextColor.SECONDARY)
                    addClassName(LumoUtility.FontSize.SMALL)
                })
            }

            add(logo, texts)
            alignItems = FlexComponent.Alignment.CENTER
        }

        val nav = SideNav().apply {
            setWidthFull()
            element.style.set("padding", "var(--lumo-space-s)")
            addItem(SideNavItem("仪表盘", DashboardView::class.java, VaadinIcon.DASHBOARD.create()))
            addItem(SideNavItem("活动管理", ActivityListView::class.java, VaadinIcon.CALENDAR.create()))
            addItem(SideNavItem("奖品管理", PrizeListView::class.java, VaadinIcon.GIFT.create()))
            addItem(SideNavItem("中奖记录", RecordListView::class.java, VaadinIcon.RECORDS.create()))
        }

        val drawerFooter = Div().apply {
            element.style.set("padding", "var(--lumo-space-s) var(--lumo-space-m)")
            element.style.set("border-top", "1px solid var(--lumo-contrast-10pct)")
            addClassName(LumoUtility.TextColor.SECONDARY)
            addClassName(LumoUtility.FontSize.XSMALL)
            text = "© 2026 Lottery Admin"
        }

        val drawerLayout = VerticalLayout().apply {
            setSizeFull()
            isPadding = false
            isSpacing = false

            add(drawerBrand, nav, drawerFooter)
            expand(nav)
        }

        addToDrawer(drawerLayout)
    }
}
