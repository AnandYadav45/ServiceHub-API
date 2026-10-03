package com.servicehub.common.audit.context;

public record AuditContextData(
        Long userId,
        String username,
        String correlationId,
        String ipAddress,
        String userAgent,
        String httpMethod,
        String requestUri
) {
}