package com.servicehub.common.audit.service;

import com.servicehub.common.audit.AuditEventRequest;
import com.servicehub.common.audit.entity.AuditEvent;
import com.servicehub.common.audit.repository.AuditEventRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditEventRepository auditEventRepository;

    public AuditServiceImpl(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @Async("auditTaskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void audit(AuditEventRequest request) {

        AuditEvent event = new AuditEvent();

        event.setEventType(request.eventType());
        event.setAction(request.action());
        event.setUserId(request.userId());
        event.setUsername(request.username());
        event.setServiceName(request.serviceName());
        event.setResourceType(request.resourceType());
        event.setResourceId(request.resourceId());
        event.setHttpMethod(request.httpMethod());
        event.setRequestUri(request.requestUri());
        event.setCorrelationId(request.correlationId());
        event.setIpAddress(request.ipAddress());
        event.setUserAgent(request.userAgent());
        event.setCountry(request.country());
        event.setRegion(request.region());
        event.setCity(request.city());
        event.setSuccess(request.success());
        event.setStatusCode(request.statusCode());
        event.setFailureReason(request.failureReason());
        event.setOldValues(request.oldValues());
        event.setNewValues(request.newValues());
        event.setMetadata(request.metadata());

        auditEventRepository.save(event);
    }
}