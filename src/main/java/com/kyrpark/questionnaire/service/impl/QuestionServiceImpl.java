package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.QuestionRepository;
import java.util.UUID;

import com.kyrpark.questionnaire.service.QuestionService;
import org.springframework.stereotype.Service;

@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository repository;

    public QuestionServiceImpl(QuestionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Question getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Question not found: " + id));
    }
}