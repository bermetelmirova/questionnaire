package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.Patient;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.PatientRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.kyrpark.questionnaire.service.PatientService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PatientServiceImpl implements PatientService {

    private final PatientRepository repository;

    public PatientServiceImpl(PatientRepository repository) {
        this.repository = repository;
    }

    @Override
    public Patient save(Patient patient) {
        return repository.save(patient);
    }

    @Override
    public Patient getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Patient not found: " + id));
    }

    @Override
    public boolean existsByAnonId(String anonId) {
        return repository.existsByAnonId(anonId);
    }

    @Override
    public Optional<Patient> findByAnonId(String anonId) {
        return repository.findByAnonId(anonId);
    }

    @Override
    public Optional<Patient> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }

    @Override
    public Page<Patient> findByClinicId(UUID clinicId, Pageable pageable) {
        return repository.findByClinicId(clinicId, pageable);
    }

    @Override
    public Page<Patient> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public List<Patient> findChangedSince(Instant since) {
        return repository.findByUpdatedAtGreaterThanOrderByUpdatedAtAsc(since);
    }
}