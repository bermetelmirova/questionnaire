package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.PatientUpload;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientUploadRepository extends JpaRepository<PatientUpload, UUID> {

    Optional<PatientUpload> findByClientUuid(UUID clientUuid);

    List<PatientUpload> findByPatientId(UUID patientId);
}
