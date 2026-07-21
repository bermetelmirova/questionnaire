package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.FormSession;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormSessionRepository extends JpaRepository<FormSession, UUID> {

    Optional<FormSession> findByClientUuid(UUID clientUuid);
}
