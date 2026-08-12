package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Patient;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PatientService {

    Patient save(Patient patient);

    Patient getById(UUID id);

    boolean existsByAnonId(String anonId);

    Optional<Patient> findByAnonId(String anonId);

    Optional<Patient> findByClientUuid(UUID clientUuid);

    Page<Patient> findByClinicId(UUID clinicId, Pageable pageable);

    Page<Patient> findAll(Pageable pageable);

    List<Patient> findChangedSince(Instant since);
}