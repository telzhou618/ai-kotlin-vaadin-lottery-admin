package com.lottery.admin.ui.activity

import com.github.mvysny.karibudsl.v10.*
import com.lottery.admin.entity.Activity
import com.lottery.admin.service.ActivityService
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.dialog.Dialog
import com.vaadin.flow.component.notification.Notification
import com.vaadin.flow.component.notification.NotificationVariant
import com.vaadin.flow.data.binder.Binder

class ActivityFormView(
    private val activityService: ActivityService,
    private val activity: Activity?,
    private val onSaved: () -> Unit
) : Dialog() {
    
    private val binder = Binder(Activity::class.java)
    private val entity = activity?.copy() ?: Activity()
    
    init {
        headerTitle = if (activity == null) "新增活动" else "编辑活动"
        
        verticalLayout {
            setWidth("500px")
            
            textField("活动名称") {
                setWidthFull()
                binder.forField(this)
                    .asRequired("活动名称不能为空")
                    .withValidator({ it.length <= 100 }, "活动名称不能超过100字符")
                    .bind(Activity::actName.name)
            }
            
            textArea("活动描述") {
                setWidthFull()
                binder.forField(this)
                    .asRequired("活动描述不能为空")
                    .withValidator({ it.length <= 512 }, "活动描述不能超过512字符")
                    .bind(Activity::actDesc.name)
            }
            
            dateTimePicker("开始时间") {
                setWidthFull()
                binder.forField(this)
                    .asRequired("开始时间不能为空")
                    .bind(Activity::startTime.name)
            }
            
            dateTimePicker("结束时间") {
                setWidthFull()
                binder.forField(this)
                    .asRequired("结束时间不能为空")
                    .bind(Activity::endTime.name)
            }
            
            select<Int> {
                label = "状态"
                setWidthFull()
                setItems(0, 1, 2)
                setItemLabelGenerator { 
                    when (it) {
                        0 -> "未开始"
                        1 -> "进行中"
                        2 -> "已结束"
                        else -> "未知"
                    }
                }
                binder.forField(this)
                    .asRequired("状态不能为空")
                    .bind(Activity::status.name)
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
            activityService.saveOrUpdate(entity)
            
            Notification.show("保存成功", 3000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS)
            
            close()
            onSaved()
        }
    }
}
