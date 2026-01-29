package com.lottery.admin.ui

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.ui.activity.ActivityListView
import com.lottery.admin.ui.prize.PrizeListView
import com.lottery.admin.ui.record.RecordListView
import com.vaadin.flow.component.applayout.AppLayout
import com.vaadin.flow.component.applayout.DrawerToggle
import com.vaadin.flow.component.html.H1
import com.vaadin.flow.component.icon.VaadinIcon
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.orderedlayout.VerticalLayout
import com.vaadin.flow.component.sidenav.SideNav
import com.vaadin.flow.component.sidenav.SideNavItem
import com.vaadin.flow.router.RouterLink
import com.vaadin.flow.theme.lumo.LumoUtility

class MainLayout : AppLayout() {
    
    init {
        // Header
        val header = com.vaadin.flow.component.orderedlayout.HorizontalLayout().apply {
            setWidthFull()
            addClassName(LumoUtility.Padding.Vertical.NONE)
            addClassName(LumoUtility.Padding.Horizontal.MEDIUM)
            
            add(DrawerToggle())
            
            val title = H1("抽奖管理后台").apply {
                addClassName(LumoUtility.FontSize.LARGE)
                addClassName(LumoUtility.Margin.NONE)
            }
            add(title)
            
            alignItems = FlexComponent.Alignment.CENTER
        }
        addToNavbar(true, header)
        
        // Drawer (左侧菜单)
        val nav = SideNav().apply {
            addItem(SideNavItem("仪表盘", DashboardView::class.java, VaadinIcon.DASHBOARD.create()))
            addItem(SideNavItem("活动管理", ActivityListView::class.java, VaadinIcon.CALENDAR.create()))
            addItem(SideNavItem("奖品管理", PrizeListView::class.java, VaadinIcon.GIFT.create()))
            addItem(SideNavItem("中奖记录", RecordListView::class.java, VaadinIcon.RECORDS.create()))
        }
        
        val drawerLayout = VerticalLayout(nav).apply {
            setSizeFull()
            isPadding = false
            isSpacing = false
        }
        
        addToDrawer(drawerLayout)
    }
}
