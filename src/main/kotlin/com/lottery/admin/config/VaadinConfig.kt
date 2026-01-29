package com.lottery.admin.config

import com.vaadin.flow.server.ServiceInitEvent
import com.vaadin.flow.server.VaadinServiceInitListener
import org.springframework.stereotype.Component

/**
 * Vaadin 配置
 * 注册全局错误处理器
 */
@Component
class VaadinConfig(
    private val globalErrorHandler: GlobalErrorHandler
) : VaadinServiceInitListener {
    
    override fun serviceInit(event: ServiceInitEvent) {
        event.source.addSessionInitListener { sessionInitEvent ->
            sessionInitEvent.session.errorHandler = globalErrorHandler
        }
    }
}
