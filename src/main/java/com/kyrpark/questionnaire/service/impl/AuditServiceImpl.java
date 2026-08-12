package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.AuditLog;
import com.kyrpark.questionnaire.repository.AuditLogRepository;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.kyrpark.questionnaire.service.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository repository;

    public AuditServiceImpl(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(UUID actorDoctorId, String action, String entityType, UUID entityId, Map<String, Object> metadata) {
        AuditLog log = new AuditLog();
        log.setActorDoctorId(actorDoctorId);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAt(Instant.now());
        log.setMetadata(metadata);
        repository.save(log);
    }
}