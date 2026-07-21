package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Family;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.FamilyRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Repository operations for {@link Family}. */
@Service
public class FamilyService {

    private final FamilyRepository repository;

    public FamilyService(FamilyRepository repository) {
        this.repository = repository;
    }

    public Family getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Family not found: " + id));
    }

    public Optional<Family> findByFamId(String famId) {
        return repository.findByFamId(famId);
    }

    public Optional<Family> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }

    public Family save(Family family) {
        return repository.save(family);
    }
}
