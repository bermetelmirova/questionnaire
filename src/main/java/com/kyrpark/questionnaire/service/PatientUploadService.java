package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.PatientUpload;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PatientUploadService {

    PatientUpload save(PatientUpload upload);

    Optional<PatientUpload> findByClientUuid(UUID clientUuid);

    List<PatientUpload> findByPatientId(UUID patientId);
}