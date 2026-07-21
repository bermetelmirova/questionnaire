package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.PatientUpload;
import com.kyrpark.questionnaire.repository.PatientUploadRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Repository operations for {@link PatientUpload}. */
@Service
public class PatientUploadService {

    private final PatientUploadRepository repository;

    public PatientUploadService(PatientUploadRepository repository) {
        this.repository = repository;
    }

    public PatientUpload save(PatientUpload upload) {
        return repository.save(upload);
    }

    public Optional<PatientUpload> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }

    public List<PatientUpload> findByPatientId(UUID patientId) {
        return repository.findByPatientId(patientId);
    }
}
