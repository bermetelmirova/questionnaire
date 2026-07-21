package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.SyncBatch;
import com.kyrpark.questionnaire.repository.SyncBatchRepository;
import org.springframework.stereotype.Service;

/** Repository operations for {@link SyncBatch}. */
@Service
public class SyncBatchService {

    private final SyncBatchRepository repository;

    public SyncBatchService(SyncBatchRepository repository) {
        this.repository = repository;
    }

    public SyncBatch save(SyncBatch batch) {
        return repository.save(batch);
    }
}
