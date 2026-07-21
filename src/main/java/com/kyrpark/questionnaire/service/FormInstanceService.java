package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.FormInstance;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.FormInstanceRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Repository operations for {@link FormInstance}. */
@Service
public class FormInstanceService {

    private final FormInstanceRepository repository;

    public FormInstanceService(FormInstanceRepository repository) {
        this.repository = repository;
    }

    public FormInstance save(FormInstance form) {
        return repository.save(form);
    }

    public FormInstance getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Form instance not found: " + id));
    }

    public Optional<FormInstance> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }

    public List<FormInstance> findChangedSince(Instant since) {
        return repository.findByUpdatedAtGreaterThanOrderByUpdatedAtAsc(since);
    }
}
