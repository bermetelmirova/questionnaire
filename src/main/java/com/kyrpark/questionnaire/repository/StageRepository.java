package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Stage;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StageRepository extends JpaRepository<Stage, UUID> {

    List<Stage> findByQuestionnaireIdOrderBySortIndexAsc(UUID questionnaireId);

    Optional<Stage> findByQuestionnaireIdAndCode(UUID questionnaireId, String code);
}