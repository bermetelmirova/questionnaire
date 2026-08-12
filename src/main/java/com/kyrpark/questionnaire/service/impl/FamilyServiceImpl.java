package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.Family;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.FamilyRepository;
import java.util.Optional;
import java.util.UUID;

import com.kyrpark.questionnaire.service.FamilyService;
import org.springframework.stereotype.Service;

@Service
public class FamilyServiceImpl implements FamilyService {

    private final FamilyRepository repository;

    public FamilyServiceImpl(FamilyRepository repository) {
        this.repository = repository;
    }

    @Override
    public Family getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Family not found: " + id));
    }

    @Override
    public Optional<Family> findByFamId(String famId) {
        return repository.findByFamId(famId);
    }

    @Override
    public Optional<Family> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }

    @Override
    public Family save(Family family) {
        return repository.save(family);
    }
}