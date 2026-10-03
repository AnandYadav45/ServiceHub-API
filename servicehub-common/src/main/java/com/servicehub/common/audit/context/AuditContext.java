package com.servicehub.common.audit.context;

import com.servicehub.common.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

@Component
public class AuditContext {

    public AuditContextData capture(HttpServletRequest request) {

        return new AuditContextData(
                CurrentUser.getUserId(),
                CurrentUser.getUsername(),
                MDC.get("correlationId"),
                resolveClientIp(request),
                request.getHeader("User-Agent"),
                request.getMethod(),
                request.getRequestURI()
        );
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor =
                request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }
}