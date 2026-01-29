package com.lottery.admin.ui.component

import com.vaadin.flow.component.confirmdialog.ConfirmDialog

/**
 * 确认对话框工具类
 */
object ConfirmDialogUtil {
    
    /**
     * 显示删除确认对话框
     * 
     * @param itemName 要删除的项目名称
     * @param onConfirm 确认删除后的回调
     */
    fun showDeleteConfirm(itemName: String, onConfirm: () -> Unit) {
        ConfirmDialog().apply {
            setHeader("删除确认")
            setText("确定要删除「$itemName」吗？删除后不可恢复。")
            
            setCancelable(true)
            setCancelText("取消")
            
            setConfirmText("确认删除")
            setConfirmButtonTheme("error primary")
            
            addConfirmListener {
                onConfirm()
            }
            
            open()
        }
    }
    
    /**
     * 显示通用确认对话框
     * 
     * @param title 标题
     * @param message 消息内容
     * @param confirmText 确认按钮文本
     * @param confirmTheme 确认按钮主题
     * @param onConfirm 确认后的回调
     */
    fun showConfirm(
        title: String,
        message: String,
        confirmText: String = "确认",
        confirmTheme: String = "primary",
        onConfirm: () -> Unit
    ) {
        ConfirmDialog().apply {
            setHeader(title)
            setText(message)
            
            setCancelable(true)
            setCancelText("取消")
            
            setConfirmText(confirmText)
            setConfirmButtonTheme(confirmTheme)
            
            addConfirmListener {
                onConfirm()
            }
            
            open()
        }
    }
}
