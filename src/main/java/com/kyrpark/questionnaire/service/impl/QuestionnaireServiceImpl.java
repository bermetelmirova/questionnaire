package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.Questionnaire;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.QuestionnaireRepository;
import java.util.List;

import com.kyrpark.questionnaire.service.QuestionnaireService;
import org.springframework.stereotype.Service;

@Service
public class QuestionnaireServiceImpl implements QuestionnaireService {

    private final QuestionnaireRepository repository;

    public QuestionnaireServiceImpl(QuestionnaireRepository repository) {
        this.repository = repository;
    }

    @Override
    public Questionnaire getByCode(String code) {
        return repository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Questionnaire not found: " + code));
    }

    @Override
    public List<Questionnaire> findAll() {
        return repository.findAll();
    }
}