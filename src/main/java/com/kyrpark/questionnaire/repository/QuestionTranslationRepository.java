package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.QuestionTranslation;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionTranslationRepository extends JpaRepository<QuestionTranslation, UUID> {
}
