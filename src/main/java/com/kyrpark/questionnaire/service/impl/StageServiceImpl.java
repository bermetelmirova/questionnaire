package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.Stage;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.StageRepository;
import com.kyrpark.questionnaire.service.StageService;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class StageServiceImpl implements StageService {

    private final StageRepository repository;

    public StageServiceImpl(StageRepository repository) {
        this.repository = repository;
    }

    @Override
    public Stage getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Stage not found: " + id));
    }

    @Override
    public List<Stage> findByQuestionnaireId(UUID questionnaireId) {
        return repository.findByQuestionnaireIdOrderBySortIndexAsc(questionnaireId);
    }
}