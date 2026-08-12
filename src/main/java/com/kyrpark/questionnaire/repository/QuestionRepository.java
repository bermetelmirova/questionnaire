package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Question;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, UUID> {

    List<Question> findByStageIdOrderBySortIndexAsc(UUID stageId);

    Optional<Question> findByStageIdAndCode(UUID stageId, String code);
}
