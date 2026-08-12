package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.PatientUpload;
import com.kyrpark.questionnaire.repository.PatientUploadRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.kyrpark.questionnaire.service.PatientUploadService;
import org.springframework.stereotype.Service;

@Service
public class PatientUploadServiceImpl implements PatientUploadService {

    private final PatientUploadRepository repository;

    public PatientUploadServiceImpl(PatientUploadRepository repository) {
        this.repository = repository;
    }

    @Override
    public PatientUpload save(PatientUpload upload) {
        return repository.save(upload);
    }

    @Override
    public Optional<PatientUpload> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }

    @Override
    public List<PatientUpload> findByPatientId(UUID patientId) {
        return repository.findByPatientId(patientId);
    }
}