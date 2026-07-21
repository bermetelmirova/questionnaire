package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Clinic;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.ClinicRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Repository operations for {@link Clinic}. */
@Service
public class ClinicService {

    private final ClinicRepository repository;

    public ClinicService(ClinicRepository repository) {
        this.repository = repository;
    }

    public Clinic getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Clinic not found: " + id));
    }

    public List<Clinic> findAll() {
        return repository.findAll();
    }

    public Clinic save(Clinic clinic) {
        return repository.save(clinic);
    }
}
