package com.lottery.admin.ui

import com.lottery.admin.ui.activity.ActivityListView
import com.lottery.admin.ui.prize.PrizeListView
import com.lottery.admin.ui.record.RecordListView
import com.vaadin.flow.component.Component
import com.vaadin.flow.component.UI
import com.vaadin.flow.component.applayout.AppLayout
import com.vaadin.flow.component.applayout.DrawerToggle
import com.vaadin.flow.component.button.Button
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.html.Div
import com.vaadin.flow.component.html.H1
import com.vaadin.flow.component.html.Span
import com.vaadin.flow.component.icon.VaadinIcon
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.orderedlayout.HorizontalLayout
import com.vaadin.flow.component.orderedlayout.VerticalLayout
import com.vaadin.flow.component.sidenav.SideNav
import com.vaadin.flow.component.sidenav.SideNavItem
import com.vaadin.flow.theme.lumo.Lumo
import com.vaadin.flow.theme.lumo.LumoUtility

class MainLayout : AppLayout() {

    init {
        primarySection = Section.DRAWER

        /* ================= 顶部 Header ================= */
        val appTitle = H1("抽奖管理后台").apply {
            addClassName(LumoUtility.FontSize.LARGE)
            addClassName(LumoUtility.Margin.NONE)
        }

        val header = HorizontalLayout().apply {
            setWidthFull()
            height = "56px"
            addClassName(LumoUtility.Padding.Horizontal.MEDIUM)

            val left = HorizontalLayout(DrawerToggle(), appTitle).apply {
                isSpacing = true
                alignItems = FlexComponent.Alignment.CENTER
            }

            val right = HorizontalLayout(createThemeToggle()).apply {
                alignItems = FlexComponent.Alignment.CENTER
            }

            add(left, right)
            expand(left)
            alignItems = FlexComponent.Alignment.CENTER
        }

        addToNavbar(true, header)

        /* ================= Drawer 顶部品牌区 ================= */
        val drawerBrand = VerticalLayout().apply {
            setWidthFull()
            isPadding = true
            isSpacing = false
            addClassName(LumoUtility.Background.CONTRAST_5)
            element.style.set("border-bottom", "1px solid var(--lumo-contrast-10pct)")

            val brandRow = HorizontalLayout().apply {
                isPadding = false
                isSpacing = true
                alignItems = FlexComponent.Alignment.CENTER

                val logo = VaadinIcon.TROPHY.create().apply {
                    element.style.set("color", "var(--lumo-primary-color)")
                    element.style.set("width", "26px")
                    element.style.set("height", "26px")
                }

                val texts = VerticalLayout().apply {
                    isPadding = false
                    isSpacing = false

                    add(Span("抽奖后台").apply {
                        element.style.set("font-weight", "600")
                    })
                    add(Span("Lottery Admin").apply {
                        addClassName(LumoUtility.TextColor.SECONDARY)
                        addClassName(LumoUtility.FontSize.SMALL)
                    })
                }

                add(logo, texts)
            }

            add(brandRow)
        }

        /* ================= 侧边导航 ================= */
        val nav = SideNav().apply {
            setWidthFull()
            addClassName(LumoUtility.Padding.SMALL)
            element.style.set("background", "var(--lumo-base-color)")
            element.style.set("border-radius", "var(--lumo-border-radius-m)")

            addItem(SideNavItem("仪表盘", DashboardView::class.java, VaadinIcon.DASHBOARD.create()))
            addItem(SideNavItem("活动管理", ActivityListView::class.java, VaadinIcon.CALENDAR.create()))
            addItem(SideNavItem("奖品管理", PrizeListView::class.java, VaadinIcon.GIFT.create()))
            addItem(SideNavItem("中奖记录", RecordListView::class.java, VaadinIcon.RECORDS.create()))
        }

        val navWrapper = Div(nav).apply {
            addClassName(LumoUtility.Padding.MEDIUM)
        }

        /* ================= Drawer Footer ================= */
        val drawerFooter = Div().apply {
            addClassName(LumoUtility.TextColor.TERTIARY)
            addClassName(LumoUtility.FontSize.XSMALL)
            addClassName(LumoUtility.Padding.MEDIUM)
            element.style.set("border-top", "1px solid var(--lumo-contrast-10pct)")
            text = "© 2026 Lottery Admin"
        }

        /* ================= Drawer 总布局 ================= */
        val drawerLayout = VerticalLayout().apply {
            setSizeFull()
            isPadding = false
            isSpacing = false

            add(drawerBrand, navWrapper, drawerFooter)
            expand(navWrapper)
        }

        addToDrawer(drawerLayout)
    }

    private fun createThemeToggle(): Component {
        val button = Button(VaadinIcon.MOON.create()).apply {
            addThemeVariants(ButtonVariant.LUMO_TERTIARY)
        }

        button.addClickListener {
            val element = UI.getCurrent().element
            val themeList = element.themeList

            if (themeList.contains(Lumo.DARK)) {
                themeList.remove(Lumo.DARK)
                button.icon = VaadinIcon.MOON.create()
            } else {
                themeList.add(Lumo.DARK)
                button.icon = VaadinIcon.SUN_O.create()
            }
        }

        return button
    }

}
