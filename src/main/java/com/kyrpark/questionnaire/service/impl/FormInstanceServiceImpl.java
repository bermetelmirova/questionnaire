package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.FormInstance;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.FormInstanceRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.kyrpark.questionnaire.service.FormInstanceService;
import org.springframework.stereotype.Service;

@Service
public class FormInstanceServiceImpl implements FormInstanceService {

    private final FormInstanceRepository repository;

    public FormInstanceServiceImpl(FormInstanceRepository repository) {
        this.repository = repository;
    }

    @Override
    public FormInstance save(FormInstance form) {
        return repository.save(form);
    }

    @Override
    public FormInstance getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Form instance not found: " + id));
    }

    @Override
    public List<FormInstance> findChangedSince(Instant since) {
        return repository.findByUpdatedAtGreaterThanOrderByUpdatedAtAsc(since);
    }
}