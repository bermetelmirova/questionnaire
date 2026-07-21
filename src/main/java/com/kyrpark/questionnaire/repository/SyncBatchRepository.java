package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.SyncBatch;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SyncBatchRepository extends JpaRepository<SyncBatch, UUID> {
}
