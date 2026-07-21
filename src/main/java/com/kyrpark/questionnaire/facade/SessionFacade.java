package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.dto.SessionDtos.AttachAudioRequest;
import com.kyrpark.questionnaire.dto.SessionDtos.CreateSessionRequest;
import com.kyrpark.questionnaire.dto.SessionDtos.CreateUploadRequest;
import com.kyrpark.questionnaire.dto.SessionDtos.SessionResponse;
import com.kyrpark.questionnaire.dto.SessionDtos.UploadResponse;
import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.entity.FormSession;
import com.kyrpark.questionnaire.entity.MediaObject;
import com.kyrpark.questionnaire.entity.Patient;
import com.kyrpark.questionnaire.entity.PatientUpload;
import com.kyrpark.questionnaire.mapper.Mappers;
import com.kyrpark.questionnaire.service.AuditService;
import com.kyrpark.questionnaire.service.FormInstanceService;
import com.kyrpark.questionnaire.service.FormSessionService;
import com.kyrpark.questionnaire.service.MediaObjectService;
import com.kyrpark.questionnaire.service.PatientService;
import com.kyrpark.questionnaire.service.PatientUploadService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Form-session (mic recording) + separate patient-upload logic. */
@Component
public class SessionFacade {

    private final FormSessionService sessionService;
    private final PatientUploadService uploadService;
    private final MediaObjectService mediaService;
    private final PatientService patientService;
    private final FormInstanceService formService;
    private final AuditService auditService;

    public SessionFacade(FormSessionService sessionService, PatientUploadService uploadService,
                         MediaObjectService mediaService, PatientService patientService,
                         FormInstanceService formService, AuditService auditService) {
        this.sessionService = sessionService;
        this.uploadService = uploadService;
        this.mediaService = mediaService;
        this.patientService = patientService;
        this.formService = formService;
        this.auditService = auditService;
    }

    @Transactional
    public SessionResponse createSession(Doctor doctor, CreateSessionRequest request) {
        if (request.clientUuid() != null) {
            var existing = sessionService.findByClientUuid(request.clientUuid());
            if (existing.isPresent()) {
                return Mappers.session(existing.get());
            }
        }
        Patient patient = patientService.getById(request.patientId());
        FormSession session = new FormSession();
        session.setPatient(patient);
        session.setDoctor(doctor);
        session.setStartedAt(request.startedAt() != null ? request.startedAt() : Instant.now());
        session.setClientUuid(request.clientUuid());
        if (request.formInstanceId() != null) {
            session.setFormInstance(formService.getById(request.formInstanceId()));
        }
        session = sessionService.save(session);
        auditService.log(doctor.getId(), "START_SESSION", "form_session", session.getId(), null);
        return Mappers.session(session);
    }

    @Transactional
    public SessionResponse attachAudio(Doctor doctor, UUID sessionId, AttachAudioRequest request) {
        FormSession session = sessionService.getById(sessionId);
        MediaObject audio = mediaService.getById(request.audioMediaId());
        session.setAudioMedia(audio);
        session.setEndedAt(request.endedAt() != null ? request.endedAt() : Instant.now());
        sessionService.save(session);
        auditService.log(doctor.getId(), "ATTACH_AUDIO", "form_session", session.getId(),
                Map.of("audioMediaId", audio.getId().toString()));
        return Mappers.session(session);
    }

    @Transactional
    public UploadResponse createUpload(Doctor doctor, UUID patientId, CreateUploadRequest request) {
        if (request.clientUuid() != null) {
            var existing = uploadService.findByClientUuid(request.clientUuid());
            if (existing.isPresent()) {
                return Mappers.upload(existing.get());
            }
        }
        Patient patient = patientService.getById(patientId);
        MediaObject media = mediaService.getById(request.mediaId());
        PatientUpload upload = new PatientUpload();
        upload.setPatient(patient);
        upload.setMedia(media);
        upload.setNote(request.note());
        upload.setUploadedBy(doctor);
        upload.setClientUuid(request.clientUuid());
        upload = uploadService.save(upload);
        auditService.log(doctor.getId(), "PATIENT_UPLOAD", "patient_upload", upload.getId(), null);
        return Mappers.upload(upload);
    }

    @Transactional(readOnly = true)
    public List<UploadResponse> listUploads(UUID patientId) {
        return uploadService.findByPatientId(patientId).stream().map(Mappers::upload).toList();
    }
}
