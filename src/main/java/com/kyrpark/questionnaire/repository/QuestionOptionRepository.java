package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.QuestionOption;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionOptionRepository extends JpaRepository<QuestionOption, UUID> {
}
