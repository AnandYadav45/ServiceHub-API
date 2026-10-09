package com.servicehub.common.audit.service;

import com.servicehub.common.dto.AuditEventRequest;

public interface AuditService {

    void audit(AuditEventRequest request);
}