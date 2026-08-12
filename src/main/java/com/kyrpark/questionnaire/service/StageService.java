package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Stage;
import java.util.List;
import java.util.UUID;

public interface StageService {

    Stage getById(UUID id);

    List<Stage> findByQuestionnaireId(UUID questionnaireId);
}