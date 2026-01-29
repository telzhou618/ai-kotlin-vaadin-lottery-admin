package com.lottery.admin.config

import com.vaadin.flow.component.UI
import com.vaadin.flow.component.notification.Notification
import com.vaadin.flow.component.notification.NotificationVariant
import com.vaadin.flow.server.ErrorEvent
import com.vaadin.flow.server.ErrorHandler
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * 全局异常处理器
 * 捕获所有未处理的异常并显示友好的错误提示
 */
@Component
class GlobalErrorHandler : ErrorHandler {
    
    private val logger = LoggerFactory.getLogger(GlobalErrorHandler::class.java)
    
    override fun error(event: ErrorEvent) {
        val throwable = event.throwable
        logger.error("发生未处理的异常", throwable)
        
        // 获取当前 UI 并显示错误通知
        UI.getCurrent()?.access {
            val errorMessage = getErrorMessage(throwable)
            Notification.show(errorMessage, 5000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR)
        }
    }
    
    /**
     * 根据异常类型生成友好的错误消息
     */
    private fun getErrorMessage(throwable: Throwable): String {
        return when {
            throwable.message?.contains("Duplicate entry") == true -> {
                "数据重复，请检查后重试"
            }
            throwable.message?.contains("foreign key constraint") == true -> {
                "数据关联错误，无法删除或修改"
            }
            throwable.message?.contains("Connection") == true -> {
                "数据库连接失败，请稍后重试"
            }
            throwable.message?.contains("timeout") == true -> {
                "操作超时，请稍后重试"
            }
            throwable is NullPointerException -> {
                "数据异常，请检查输入"
            }
            throwable is IllegalArgumentException -> {
                "参数错误：${throwable.message ?: "请检查输入"}"
            }
            throwable is IllegalStateException -> {
                "状态错误：${throwable.message ?: "操作失败"}"
            }
            else -> {
                "操作失败：${throwable.message ?: "未知错误"}"
            }
        }
    }
}
