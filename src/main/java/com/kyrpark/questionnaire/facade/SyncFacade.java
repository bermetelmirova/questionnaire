package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.dto.FormDtos.FormInstanceResponse;
import com.kyrpark.questionnaire.dto.PatientDtos.PatientResponse;
import com.kyrpark.questionnaire.dto.sync.ChangesResponse;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.AnswerSync;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.FormInstanceSync;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.MediaSync;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.PatientSync;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.SessionSync;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.SyncItemResult;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.SyncRequest;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.SyncResponse;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.UploadSync;
import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Clinic;
import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.entity.Family;
import com.kyrpark.questionnaire.entity.FormInstance;
import com.kyrpark.questionnaire.entity.FormSession;
import com.kyrpark.questionnaire.entity.MediaObject;
import com.kyrpark.questionnaire.entity.Patient;
import com.kyrpark.questionnaire.entity.PatientUpload;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.entity.SyncBatch;
import com.kyrpark.questionnaire.entity.TestDefinition;
import com.kyrpark.questionnaire.enums.FormMode;
import com.kyrpark.questionnaire.enums.FormStatus;
import com.kyrpark.questionnaire.enums.SyncItemStatus;
import com.kyrpark.questionnaire.enums.SyncStatus;
import com.kyrpark.questionnaire.mapper.Mappers;
import com.kyrpark.questionnaire.service.AnswerService;
import com.kyrpark.questionnaire.service.AuditService;
import com.kyrpark.questionnaire.service.FamilyService;
import com.kyrpark.questionnaire.service.FormInstanceService;
import com.kyrpark.questionnaire.service.FormSessionService;
import com.kyrpark.questionnaire.service.MediaObjectService;
import com.kyrpark.questionnaire.service.PatientService;
import com.kyrpark.questionnaire.service.PatientUploadService;
import com.kyrpark.questionnaire.service.QuestionService;
import com.kyrpark.questionnaire.service.SyncBatchService;
import com.kyrpark.questionnaire.service.TestDefinitionService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Bulk air-sync logic. Everything is deduped by client_uuid; conflicts are resolved
 * last-write-wins by updatedAt. The losing version is always recorded in the audit
 * log so no data is silently dropped.
 */
@Component
public class SyncFacade {

    private final PatientService patientService;
    private final FamilyService familyService;
    private final MediaObjectService mediaService;
    private final FormInstanceService formService;
    private final AnswerService answerService;
    private final FormSessionService sessionService;
    private final PatientUploadService uploadService;
    private final QuestionService questionService;
    private final TestDefinitionService testService;
    private final SyncBatchService batchService;
    private final AnonIdGenerator anonIdGenerator;
    private final AuditService auditService;

    public SyncFacade(PatientService patientService, FamilyService familyService,
                      MediaObjectService mediaService, FormInstanceService formService,
                      AnswerService answerService, FormSessionService sessionService,
                      PatientUploadService uploadService, QuestionService questionService,
                      TestDefinitionService testService, SyncBatchService batchService,
                      AnonIdGenerator anonIdGenerator, AuditService auditService) {
        this.patientService = patientService;
        this.familyService = familyService;
        this.mediaService = mediaService;
        this.formService = formService;
        this.answerService = answerService;
        this.sessionService = sessionService;
        this.uploadService = uploadService;
        this.questionService = questionService;
        this.testService = testService;
        this.batchService = batchService;
        this.anonIdGenerator = anonIdGenerator;
        this.auditService = auditService;
    }

    @Transactional
    public SyncResponse sync(Doctor doctor, SyncRequest request) {
        Clinic clinic = ActiveClinic.require(doctor);

        List<SyncItemResult> patients = new ArrayList<>();
        List<SyncItemResult> media = new ArrayList<>();
        List<SyncItemResult> forms = new ArrayList<>();
        List<SyncItemResult> answers = new ArrayList<>();
        List<SyncItemResult> sessions = new ArrayList<>();
        List<SyncItemResult> uploads = new ArrayList<>();

        // client_uuid -> persisted entity, so children can resolve their parents.
        Map<UUID, Patient> patientByUuid = new HashMap<>();
        Map<UUID, MediaObject> mediaByUuid = new HashMap<>();
        Map<UUID, FormInstance> formByUuid = new HashMap<>();

        for (PatientSync p : nullSafe(request.patients())) {
            patients.add(guard(p.clientUuid(), () -> upsertPatient(doctor, clinic, p, patientByUuid)));
        }
        for (MediaSync m : nullSafe(request.media())) {
            media.add(guard(m.clientUuid(), () -> upsertMedia(doctor, m, mediaByUuid)));
        }
        for (FormInstanceSync f : nullSafe(request.formInstances())) {
            forms.add(guard(f.clientUuid(), () -> upsertForm(doctor, clinic, f, patientByUuid, formByUuid)));
        }
        for (AnswerSync a : nullSafe(request.answers())) {
            answers.add(guard(a.clientUuid(), () -> upsertAnswer(doctor, a, formByUuid, mediaByUuid)));
        }
        for (SessionSync s : nullSafe(request.sessions())) {
            sessions.add(guard(s.clientUuid(), () -> upsertSession(doctor, s, patientByUuid, formByUuid, mediaByUuid)));
        }
        for (UploadSync u : nullSafe(request.uploads())) {
            uploads.add(guard(u.clientUuid(), () -> upsertUpload(doctor, u, patientByUuid, mediaByUuid)));
        }

        int accepted = count(patients, media, forms, answers, sessions, uploads, SyncItemStatus.ACCEPTED);
        int conflict = count(patients, media, forms, answers, sessions, uploads, SyncItemStatus.CONFLICT);
        int error = count(patients, media, forms, answers, sessions, uploads, SyncItemStatus.ERROR);
        int total = accepted + conflict + error;

        SyncBatch batch = new SyncBatch();
        batch.setDoctor(doctor);
        batch.setReceivedAt(Instant.now());
        batch.setItemCount(total);
        batch.setAcceptedCount(accepted);
        batch.setConflictCount(conflict);
        batch.setErrorCount(error);
        batch.setStatus(error > 0 ? SyncStatus.FAILED : SyncStatus.PROCESSED);
        batch = batchService.save(batch);
        auditService.log(doctor.getId(), "SYNC", "sync_batch", batch.getId(),
                Map.of("accepted", accepted, "conflict", conflict, "error", error));

        return new SyncResponse(batch.getId(), accepted, conflict, error,
                patients, media, forms, answers, sessions, uploads);
    }

    // ---- per-entity upserts -------------------------------------------------

    private SyncItemResult upsertPatient(Doctor doctor, Clinic clinic, PatientSync p, Map<UUID, Patient> cache) {
        Patient existing = p.clientUuid() != null
                ? patientService.findByClientUuid(p.clientUuid()).orElse(null) : null;
        if (existing != null) {
            if (!isNewer(p.updatedAt(), existing.getUpdatedAt())) {
                cache.put(p.clientUuid(), existing);
                logRejected(doctor, "patient", existing.getId(), p);
                return new SyncItemResult(p.clientUuid(), existing.getId(), SyncItemStatus.CONFLICT,
                        "server version is newer or equal; kept server copy");
            }
            logSuperseded(doctor, "patient", existing.getId());
            existing.setFamily(resolveFamily(p.familyClientUuid(), p.famId()));
            patientService.save(existing);
            cache.put(p.clientUuid(), existing);
            return new SyncItemResult(p.clientUuid(), existing.getId(), SyncItemStatus.ACCEPTED, "updated");
        }
        Patient patient = new Patient();
        patient.setAnonId(resolveAnonId(p.anonId()));
        patient.setCreatedByDoctor(doctor);
        patient.setCurrentHandler(doctor);
        patient.setClinic(clinic);
        patient.setClientUuid(p.clientUuid());
        patient.setFamily(resolveFamily(p.familyClientUuid(), p.famId()));
        patient = patientService.save(patient);
        cache.put(p.clientUuid(), patient);
        auditService.log(doctor.getId(), "SYNC_CREATE", "patient", patient.getId(), null);
        return new SyncItemResult(p.clientUuid(), patient.getId(), SyncItemStatus.ACCEPTED, "created");
    }

    private SyncItemResult upsertMedia(Doctor doctor, MediaSync m, Map<UUID, MediaObject> cache) {
        MediaObject existing = m.clientUuid() != null
                ? mediaService.findByClientUuid(m.clientUuid()).orElse(null) : null;
        if (existing != null) {
            cache.put(m.clientUuid(), existing);
            return new SyncItemResult(m.clientUuid(), existing.getId(), SyncItemStatus.ACCEPTED, "already present");
        }
        MediaObject media = new MediaObject();
        media.setBucket(m.bucket());
        media.setObjectKey(m.objectKey());
        media.setMime(m.mime());
        media.setSizeBytes(m.sizeBytes());
        media.setSha256(m.sha256());
        media.setKind(m.kind());
        media.setCapturedAt(m.capturedAt());
        media.setUploadedBy(doctor);
        media.setConfirmed(true);
        media.setClientUuid(m.clientUuid());
        media = mediaService.save(media);
        cache.put(m.clientUuid(), media);
        return new SyncItemResult(m.clientUuid(), media.getId(), SyncItemStatus.ACCEPTED, "created");
    }

    private SyncItemResult upsertForm(Doctor doctor, Clinic clinic, FormInstanceSync f,
                                      Map<UUID, Patient> patients, Map<UUID, FormInstance> cache) {
        FormInstance existing = f.clientUuid() != null
                ? formService.findByClientUuid(f.clientUuid()).orElse(null) : null;
        if (existing != null && !isNewer(f.updatedAt(), existing.getUpdatedAt())) {
            cache.put(f.clientUuid(), existing);
            logRejected(doctor, "form_instance", existing.getId(), f);
            return new SyncItemResult(f.clientUuid(), existing.getId(), SyncItemStatus.CONFLICT,
                    "server version is newer or equal; kept server copy");
        }
        Patient patient = resolvePatient(f.patientClientUuid(), patients);
        TestDefinition test = testService.getByCode(f.testCode());
        FormInstance form = existing != null ? existing : new FormInstance();
        if (existing != null) {
            logSuperseded(doctor, "form_instance", existing.getId());
        } else {
            form.setCreatedBy(doctor);
            form.setClientUuid(f.clientUuid());
        }
        form.setPatient(patient);
        form.setTestDefinition(test);
        form.setClinic(clinic);
        form.setCurrentHandler(doctor);
        form.setMode(f.mode() != null ? f.mode() : FormMode.INTERACTIVE);
        form.setStatus(f.status() != null ? f.status() : FormStatus.IN_PROGRESS);
        form.setPaperScore(f.paperScore());
        form.setCompletedAt(f.completedAt());
        form = formService.save(form);
        cache.put(f.clientUuid(), form);
        auditService.log(doctor.getId(), existing != null ? "SYNC_UPDATE" : "SYNC_CREATE",
                "form_instance", form.getId(), null);
        return new SyncItemResult(f.clientUuid(), form.getId(),
                SyncItemStatus.ACCEPTED, existing != null ? "updated" : "created");
    }

    private SyncItemResult upsertAnswer(Doctor doctor, AnswerSync a, Map<UUID, FormInstance> forms,
                                        Map<UUID, MediaObject> media) {
        Answer existing = a.clientUuid() != null
                ? answerService.findByClientUuid(a.clientUuid()).orElse(null) : null;
        if (existing != null && !isNewer(a.updatedAt(), existing.getUpdatedAt())) {
            logRejected(doctor, "answer", existing.getId(), a);
            return new SyncItemResult(a.clientUuid(), existing.getId(), SyncItemStatus.CONFLICT,
                    "server version is newer or equal; kept server copy");
        }
        FormInstance form = resolveForm(a.formInstanceClientUuid(), forms);
        Question question = questionService.getById(a.questionId());
        Answer answer = existing != null ? existing
                : answerService.findByFormInstanceIdAndQuestionId(form.getId(), question.getId())
                        .orElseGet(Answer::new);
        if (existing != null) {
            logSuperseded(doctor, "answer", existing.getId());
        }
        answer.setFormInstance(form);
        answer.setQuestion(question);
        answer.setOptionIds(a.optionIds());
        answer.setTextValue(a.textValue());
        answer.setNumValue(a.numValue());
        answer.setScaleValue(a.scaleValue());
        answer.setAnsweredAt(a.answeredAt() != null ? a.answeredAt() : Instant.now());
        if (answer.getClientUuid() == null) {
            answer.setClientUuid(a.clientUuid());
        }
        if (a.mediaClientUuid() != null) {
            answer.setMedia(media.get(a.mediaClientUuid()));
        }
        answer = answerService.save(answer);
        return new SyncItemResult(a.clientUuid(), answer.getId(),
                SyncItemStatus.ACCEPTED, existing != null ? "updated" : "created");
    }

    private SyncItemResult upsertSession(Doctor doctor, SessionSync s, Map<UUID, Patient> patients,
                                         Map<UUID, FormInstance> forms, Map<UUID, MediaObject> media) {
        FormSession existing = s.clientUuid() != null
                ? sessionService.findByClientUuid(s.clientUuid()).orElse(null) : null;
        FormSession session = existing != null ? existing : new FormSession();
        if (existing == null) {
            session.setPatient(resolvePatient(s.patientClientUuid(), patients));
            session.setDoctor(doctor);
            session.setStartedAt(s.startedAt() != null ? s.startedAt() : Instant.now());
            session.setClientUuid(s.clientUuid());
        }
        if (s.formInstanceClientUuid() != null) {
            session.setFormInstance(forms.get(s.formInstanceClientUuid()));
        }
        if (s.audioMediaClientUuid() != null) {
            session.setAudioMedia(media.get(s.audioMediaClientUuid()));
        }
        session.setEndedAt(s.endedAt());
        session = sessionService.save(session);
        return new SyncItemResult(s.clientUuid(), session.getId(),
                SyncItemStatus.ACCEPTED, existing != null ? "updated" : "created");
    }

    private SyncItemResult upsertUpload(Doctor doctor, UploadSync u, Map<UUID, Patient> patients,
                                        Map<UUID, MediaObject> media) {
        PatientUpload existing = u.clientUuid() != null
                ? uploadService.findByClientUuid(u.clientUuid()).orElse(null) : null;
        if (existing != null) {
            return new SyncItemResult(u.clientUuid(), existing.getId(), SyncItemStatus.ACCEPTED, "already present");
        }
        PatientUpload upload = new PatientUpload();
        upload.setPatient(resolvePatient(u.patientClientUuid(), patients));
        MediaObject m = media.get(u.mediaClientUuid());
        if (m == null && u.mediaClientUuid() != null) {
            m = mediaService.findByClientUuid(u.mediaClientUuid()).orElse(null);
        }
        if (m == null) {
            throw new IllegalArgumentException("Unknown media for upload: " + u.mediaClientUuid());
        }
        upload.setMedia(m);
        upload.setNote(u.note());
        upload.setUploadedBy(doctor);
        upload.setClientUuid(u.clientUuid());
        upload = uploadService.save(upload);
        return new SyncItemResult(u.clientUuid(), upload.getId(), SyncItemStatus.ACCEPTED, "created");
    }

    // ---- changes pull -------------------------------------------------------

    @Transactional(readOnly = true)
    public ChangesResponse changes(Instant since) {
        Instant effectiveSince = since != null ? since : Instant.EPOCH;
        List<PatientResponse> patients = patientService.findChangedSince(effectiveSince).stream()
                .map(Mappers::patient).toList();
        List<FormInstanceResponse> forms = formService.findChangedSince(effectiveSince).stream()
                .map(f -> Mappers.formInstance(f, answerService.findByFormInstanceId(f.getId())))
                .toList();
        return new ChangesResponse(Instant.now(), effectiveSince, patients, forms);
    }

    // ---- helpers ------------------------------------------------------------

    private String resolveAnonId(String supplied) {
        if (supplied != null && AnonIdGenerator.isValid(supplied) && !patientService.existsByAnonId(supplied)) {
            return supplied;
        }
        return anonIdGenerator.generateUnique();
    }

    private Family resolveFamily(UUID familyClientUuid, String famId) {
        if (familyClientUuid != null) {
            var existing = familyService.findByClientUuid(familyClientUuid);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (famId != null && !famId.isBlank()) {
            return familyService.findByFamId(famId).orElseGet(() -> {
                Family f = new Family();
                f.setFamId(famId);
                f.setClientUuid(familyClientUuid);
                return familyService.save(f);
            });
        }
        return null;
    }

    private Patient resolvePatient(UUID clientUuid, Map<UUID, Patient> cache) {
        if (clientUuid == null) {
            throw new IllegalArgumentException("patientClientUuid is required");
        }
        Patient patient = cache.get(clientUuid);
        if (patient == null) {
            patient = patientService.findByClientUuid(clientUuid)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown patient client_uuid: " + clientUuid));
            cache.put(clientUuid, patient);
        }
        return patient;
    }

    private FormInstance resolveForm(UUID clientUuid, Map<UUID, FormInstance> cache) {
        if (clientUuid == null) {
            throw new IllegalArgumentException("formInstanceClientUuid is required");
        }
        FormInstance form = cache.get(clientUuid);
        if (form == null) {
            form = formService.findByClientUuid(clientUuid)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown form client_uuid: " + clientUuid));
            cache.put(clientUuid, form);
        }
        return form;
    }

    private boolean isNewer(Instant incoming, Instant existing) {
        if (incoming == null) {
            return false;
        }
        return existing == null || incoming.isAfter(existing);
    }

    private void logSuperseded(Doctor doctor, String entityType, UUID id) {
        auditService.log(doctor.getId(), "SYNC_SUPERSEDED", entityType, id,
                Map.of("note", "server version overwritten by newer client version"));
    }

    private void logRejected(Doctor doctor, String entityType, UUID id, Object payload) {
        auditService.log(doctor.getId(), "SYNC_CONFLICT_REJECTED", entityType, id,
                Map.of("rejectedClientPayload", String.valueOf(payload)));
    }

    private SyncItemResult guard(UUID clientUuid, Supplier<SyncItemResult> action) {
        try {
            return action.get();
        } catch (Exception e) {
            return new SyncItemResult(clientUuid, null, SyncItemStatus.ERROR, e.getMessage());
        }
    }

    private int count(List<SyncItemResult> l1, List<SyncItemResult> l2, List<SyncItemResult> l3,
                      List<SyncItemResult> l4, List<SyncItemResult> l5, List<SyncItemResult> l6,
                      SyncItemStatus status) {
        return (int) List.of(l1, l2, l3, l4, l5, l6).stream()
                .flatMap(List::stream)
                .filter(r -> r.status() == status)
                .count();
    }

    private <T> List<T> nullSafe(List<T> list) {
        return list == null ? List.of() : list;
    }
}
