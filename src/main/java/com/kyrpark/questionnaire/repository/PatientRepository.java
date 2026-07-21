package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Patient;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    boolean existsByAnonId(String anonId);

    Optional<Patient> findByAnonId(String anonId);

    Optional<Patient> findByClientUuid(UUID clientUuid);

    Page<Patient> findByClinicId(UUID clinicId, Pageable pageable);

    List<Patient> findByUpdatedAtGreaterThanOrderByUpdatedAtAsc(Instant since);
}
