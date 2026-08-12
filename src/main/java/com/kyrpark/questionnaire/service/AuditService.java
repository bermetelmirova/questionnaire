package com.kyrpark.questionnaire.service;

import java.util.Map;
import java.util.UUID;

public interface AuditService {

    void log(UUID actorDoctorId, String action, String entityType, UUID entityId, Map<String, Object> metadata);
}