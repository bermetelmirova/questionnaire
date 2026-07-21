package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.AuditLog;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
}
