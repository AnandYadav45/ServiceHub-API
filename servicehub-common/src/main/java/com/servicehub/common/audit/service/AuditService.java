package com.servicehub.common.audit.service;

import com.servicehub.common.audit.AuditEventRequest;

public interface AuditService {

    void audit(AuditEventRequest request);
}