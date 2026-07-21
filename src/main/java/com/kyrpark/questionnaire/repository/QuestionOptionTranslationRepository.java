package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.QuestionOptionTranslation;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionOptionTranslationRepository extends JpaRepository<QuestionOptionTranslation, UUID> {
}
