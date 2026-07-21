package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Patient;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.PatientRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/** Repository operations for {@link Patient}. */
@Service
public class PatientService {

    private final PatientRepository repository;

    public PatientService(PatientRepository repository) {
        this.repository = repository;
    }

    public Patient save(Patient patient) {
        return repository.save(patient);
    }

    public Patient getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Patient not found: " + id));
    }

    public boolean existsByAnonId(String anonId) {
        return repository.existsByAnonId(anonId);
    }

    public Optional<Patient> findByAnonId(String anonId) {
        return repository.findByAnonId(anonId);
    }

    public Optional<Patient> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }

    public Page<Patient> findByClinicId(UUID clinicId, Pageable pageable) {
        return repository.findByClinicId(clinicId, pageable);
    }

    public Page<Patient> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public List<Patient> findChangedSince(Instant since) {
        return repository.findByUpdatedAtGreaterThanOrderByUpdatedAtAsc(since);
    }
}
