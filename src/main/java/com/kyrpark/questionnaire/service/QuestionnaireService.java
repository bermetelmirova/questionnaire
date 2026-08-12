package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Questionnaire;
import java.util.List;

public interface QuestionnaireService {

    Questionnaire getByCode(String code);

    List<Questionnaire> findAll();
}