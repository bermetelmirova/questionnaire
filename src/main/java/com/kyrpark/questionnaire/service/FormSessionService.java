package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.FormSession;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.FormSessionRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Repository operations for {@link FormSession}. */
@Service
public class FormSessionService {

    private final FormSessionRepository repository;

    public FormSessionService(FormSessionRepository repository) {
        this.repository = repository;
    }

    public FormSession save(FormSession session) {
        return repository.save(session);
    }

    public FormSession getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Session not found: " + id));
    }

    public Optional<FormSession> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }
}
