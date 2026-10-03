package com.servicehub.common.audit.repository;

import com.servicehub.common.audit.entity.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditEventRepository
        extends JpaRepository<AuditEvent, Long> {

    boolean existsByEventId(UUID eventId);
}