package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.SyncBatch;
import com.kyrpark.questionnaire.repository.SyncBatchRepository;
import com.kyrpark.questionnaire.service.SyncBatchService;
import org.springframework.stereotype.Service;

@Service
public class SyncBatchServiceImpl implements SyncBatchService {

    private final SyncBatchRepository repository;

    public SyncBatchServiceImpl(SyncBatchRepository repository) {
        this.repository = repository;
    }

    @Override
    public SyncBatch save(SyncBatch batch) {
        return repository.save(batch);
    }
}