package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Question;
import java.util.UUID;

public interface QuestionService {

    Question getById(UUID id);
}