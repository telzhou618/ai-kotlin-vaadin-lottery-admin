package com.lottery.admin.ui.prize

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.entity.Activity
import com.lottery.admin.entity.Prize
import com.lottery.admin.service.ActivityService
import com.lottery.admin.service.PrizeService
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.dialog.Dialog
import com.vaadin.flow.component.notification.Notification
import com.vaadin.flow.component.notification.NotificationVariant
import com.vaadin.flow.data.binder.Binder
import java.math.BigDecimal

class PrizeFormView(
    private val prizeService: PrizeService,
    private val activityService: ActivityService,
    private val prize: Prize?,
    private val onSaved: () -> Unit
) : Dialog() {
    
    private val binder = Binder(Prize::class.java)
    private val entity = prize?.copy() ?: Prize()
    
    init {
        headerTitle = if (prize == null) "新增奖品" else "编辑奖品"
        
        verticalLayout {
            setWidth("500px")
            
            // 查询所有活动
            val activities = activityService.list()
            
            select<Activity> {
                label = "活动"
                setWidthFull()
                setItems(activities)
                setItemLabelGenerator { "${it.actName} (ID: ${it.id})" }
                
                binder.forField(this)
                    .asRequired("请选择活动")
                    .bind(
                        { prize -> activities.find { it.id == prize.activityId } },
                        { obj, value -> obj.activityId = value?.id ?: 0 }
                    )
            }
            
            textField("奖品名称") {
                setWidthFull()
                binder.forField(this)
                    .asRequired("奖品名称不能为空")
                    .withValidator({ it.length <= 100 }, "奖品名称不能超过100字符")
                    .bind(Prize::name.name)
            }
            
            integerField("总数量") {
                setWidthFull()
                binder.forField(this)
                    .asRequired("总数量不能为空")
                    .withValidator({ it > 0 }, "总数量必须大于0")
                    .bind(Prize::quantity.name)
            }
            
            integerField("剩余数量") {
                setWidthFull()
                binder.forField(this)
                    .asRequired("剩余数量不能为空")
                    .withValidator({ it >= 0 }, "剩余数量不能小于0")
                    .bind(Prize::remaining.name)
            }
            
            numberField("中奖概率 (0.0001 ~ 1.0000)") {
                setWidthFull()
                step = 0.0001
                min = 0.0001
                max = 1.0
                binder.forField(this)
                    .asRequired("中奖概率不能为空")
                    .withValidator({ it >= 0.0001 && it <= 1.0 }, "中奖概率必须在0.0001到1.0之间")
                    .bind(
                        { it.probability.toDouble() },
                        { obj, value -> obj.probability = BigDecimal.valueOf(value) }
                    )
            }
        }
        
        footer.add(
            com.vaadin.flow.component.button.Button("取消").apply {
                addClickListener { close() }
            },
            com.vaadin.flow.component.button.Button("保存").apply {
                addThemeVariants(ButtonVariant.LUMO_PRIMARY)
                addClickListener { save() }
            }
        )
        
        binder.readBean(entity)
    }
    
    private fun save() {
        if (binder.validate().isOk) {
            binder.writeBean(entity)
            prizeService.saveOrUpdate(entity)
            
            Notification.show("保存成功", 3000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS)
            
            close()
            onSaved()
        }
    }
}
