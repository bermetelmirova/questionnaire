package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.dto.PatientDtos.CreatePatientRequest;
import com.kyrpark.questionnaire.dto.PatientDtos.PatientResponse;
import com.kyrpark.questionnaire.entity.Clinic;
import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.entity.Family;
import com.kyrpark.questionnaire.entity.Patient;
import com.kyrpark.questionnaire.exception.ApiExceptions.BadRequestException;
import com.kyrpark.questionnaire.mapper.Mappers;
import com.kyrpark.questionnaire.service.AuditService;
import com.kyrpark.questionnaire.service.FamilyService;
import com.kyrpark.questionnaire.service.PatientService;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Anonymous patient creation + lookup logic. */
@Component
public class PatientFacade {

    private final PatientService patientService;
    private final FamilyService familyService;
    private final AnonIdGenerator anonIdGenerator;
    private final AuditService auditService;

    public PatientFacade(PatientService patientService, FamilyService familyService,
                         AnonIdGenerator anonIdGenerator, AuditService auditService) {
        this.patientService = patientService;
        this.familyService = familyService;
        this.anonIdGenerator = anonIdGenerator;
        this.auditService = auditService;
    }

    @Transactional
    public PatientResponse create(Doctor doctor, CreatePatientRequest request) {
        Clinic clinic = ActiveClinic.require(doctor);

        // Idempotency: a resend of the same client_uuid returns the existing patient.
        if (request.clientUuid() != null) {
            var existing = patientService.findByClientUuid(request.clientUuid());
            if (existing.isPresent()) {
                return Mappers.patient(existing.get());
            }
        }

        Patient patient = new Patient();
        patient.setAnonId(resolveAnonId(request.anonId()));
        patient.setCreatedByDoctor(doctor);
        patient.setCurrentHandler(doctor);
        patient.setClinic(clinic);
        patient.setClientUuid(request.clientUuid());
        patient.setFamily(resolveFamily(request.familyId(), request.famId()));

        patient = patientService.save(patient);
        auditService.log(doctor.getId(), "CREATE", "patient", patient.getId(),
                Map.of("anonId", patient.getAnonId()));
        return Mappers.patient(patient);
    }

    private String resolveAnonId(String supplied) {
        if (supplied == null || supplied.isBlank()) {
            return anonIdGenerator.generateUnique();
        }
        String candidate = supplied.trim().toUpperCase();
        if (!AnonIdGenerator.isValid(candidate)) {
            throw new BadRequestException("anonId must be 2 uppercase letters + 6 digits");
        }
        // Client-supplied id collision handling: generate a fresh one instead of failing.
        if (patientService.existsByAnonId(candidate)) {
            return anonIdGenerator.generateUnique();
        }
        return candidate;
    }

    private Family resolveFamily(UUID familyId, String famId) {
        if (familyId != null) {
            return familyService.getById(familyId);
        }
        if (famId != null && !famId.isBlank()) {
            return familyService.findByFamId(famId).orElseGet(() -> {
                Family f = new Family();
                f.setFamId(famId.trim());
                return familyService.save(f);
            });
        }
        return null;
    }

    @Transactional(readOnly = true)
    public PatientResponse get(UUID id) {
        return Mappers.patient(patientService.getById(id));
    }

    @Transactional(readOnly = true)
    public Page<PatientResponse> list(UUID clinicId, Pageable pageable) {
        Page<Patient> page = clinicId != null
                ? patientService.findByClinicId(clinicId, pageable)
                : patientService.findAll(pageable);
        return page.map(Mappers::patient);
    }
}
