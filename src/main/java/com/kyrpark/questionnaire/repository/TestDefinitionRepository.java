package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.TestDefinition;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestDefinitionRepository extends JpaRepository<TestDefinition, UUID> {

    Optional<TestDefinition> findByCode(String code);
}
