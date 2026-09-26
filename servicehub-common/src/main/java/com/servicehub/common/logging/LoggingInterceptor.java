package com.servicehub.common.logging;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoggingInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger("com.servicehub.controller");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod handlerMethod) {
            log.info("[{}] Dispatching to {}#{}", MDC.get(CorrelationIdFilter.MDC_KEY),
                    handlerMethod.getBeanType().getSimpleName(), handlerMethod.getMethod().getName());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (handler instanceof HandlerMethod handlerMethod && ex != null) {
            log.warn("{}#{} completed with exception: {}",
                    handlerMethod.getBeanType().getSimpleName(), handlerMethod.getMethod().getName(), ex.getMessage());
        }
    }
}
