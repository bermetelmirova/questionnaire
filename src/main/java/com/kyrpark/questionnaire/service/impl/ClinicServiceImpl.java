package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.Clinic;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.ClinicRepository;
import java.util.List;
import java.util.UUID;

import com.kyrpark.questionnaire.service.ClinicService;
import org.springframework.stereotype.Service;

@Service
public class ClinicServiceImpl implements ClinicService {

    private final ClinicRepository repository;

    public ClinicServiceImpl(ClinicRepository repository) {
        this.repository = repository;
    }

    @Override
    public Clinic getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Clinic not found: " + id));
    }

    @Override
    public List<Clinic> findAll() {
        return repository.findAll();
    }

    @Override
    public Clinic save(Clinic clinic) {
        return repository.save(clinic);
    }
}