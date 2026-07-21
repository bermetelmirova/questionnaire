package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.AuditLog;
import com.kyrpark.questionnaire.repository.AuditLogRepository;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Writes append-only audit rows. Runs in its own transaction so audit never blocks. */
@Service
public class AuditService {

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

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
