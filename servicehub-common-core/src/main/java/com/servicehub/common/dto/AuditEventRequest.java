package com.servicehub.common.dto;

import com.servicehub.common.enums.AuditAction;
import com.servicehub.common.enums.AuditEventType;

public record AuditEventRequest(
        AuditEventType eventType,

        AuditAction action,

        Long userId,

        String username,

        String serviceName,

        String resourceType,

        String resourceId,

        String httpMethod,

        String requestUri,

        String correlationId,

        String ipAddress,

        String userAgent,

        String country,

        String region,

        String city,

        boolean success,

        Integer statusCode,

        String failureReason,

        String oldValues,

        String newValues,

        String metadata
) {
}
