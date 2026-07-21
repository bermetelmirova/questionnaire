package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.dto.FormDtos.AnswerItem;
import com.kyrpark.questionnaire.dto.FormDtos.CompleteFormRequest;
import com.kyrpark.questionnaire.dto.FormDtos.FormInstanceResponse;
import com.kyrpark.questionnaire.dto.FormDtos.HandoffRequest;
import com.kyrpark.questionnaire.dto.FormDtos.StartFormRequest;
import com.kyrpark.questionnaire.dto.FormDtos.SubmitAnswersRequest;
import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Clinic;
import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.entity.FormInstance;
import com.kyrpark.questionnaire.entity.MediaObject;
import com.kyrpark.questionnaire.entity.Patient;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.entity.TestDefinition;
import com.kyrpark.questionnaire.enums.FormMode;
import com.kyrpark.questionnaire.enums.FormStatus;
import com.kyrpark.questionnaire.exception.ApiExceptions.BadRequestException;
import com.kyrpark.questionnaire.mapper.Mappers;
import com.kyrpark.questionnaire.service.AnswerService;
import com.kyrpark.questionnaire.service.AuditService;
import com.kyrpark.questionnaire.service.DoctorService;
import com.kyrpark.questionnaire.service.FormInstanceService;
import com.kyrpark.questionnaire.service.MediaObjectService;
import com.kyrpark.questionnaire.service.PatientService;
import com.kyrpark.questionnaire.service.QuestionService;
import com.kyrpark.questionnaire.service.TestDefinitionService;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Form instance lifecycle: start, answer, complete, handoff. */
@Component
public class FormFacade {

    private final FormInstanceService formService;
    private final AnswerService answerService;
    private final QuestionService questionService;
    private final TestDefinitionService testService;
    private final MediaObjectService mediaService;
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final AnswerValidator validator;
    private final AuditService auditService;

    public FormFacade(FormInstanceService formService, AnswerService answerService,
                      QuestionService questionService, TestDefinitionService testService,
                      MediaObjectService mediaService, DoctorService doctorService,
                      PatientService patientService, AnswerValidator validator, AuditService auditService) {
        this.formService = formService;
        this.answerService = answerService;
        this.questionService = questionService;
        this.testService = testService;
        this.mediaService = mediaService;
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.validator = validator;
        this.auditService = auditService;
    }

    @Transactional
    public FormInstanceResponse start(Doctor doctor, UUID patientId, String testCode, StartFormRequest request) {
        if (request.clientUuid() != null) {
            var existing = formService.findByClientUuid(request.clientUuid());
            if (existing.isPresent()) {
                return response(existing.get());
            }
        }
        Clinic clinic = ActiveClinic.require(doctor);
        Patient patient = patientService.getById(patientId);
        TestDefinition test = testService.getByCode(testCode);

        FormMode mode = request.mode() != null ? request.mode() : FormMode.INTERACTIVE;
        if (mode == FormMode.PAPER && !test.isSupportsPaperMode()) {
            throw new BadRequestException("Test " + testCode + " does not support paper mode");
        }

        FormInstance form = new FormInstance();
        form.setPatient(patient);
        form.setTestDefinition(test);
        form.setClinic(clinic);
        form.setStatus(FormStatus.IN_PROGRESS);
        form.setMode(mode);
        form.setPaperScore(request.paperScore());
        form.setCreatedBy(doctor);
        form.setCurrentHandler(doctor);
        form.setClientUuid(request.clientUuid());
        form = formService.save(form);

        auditService.log(doctor.getId(), "START_FORM", "form_instance", form.getId(),
                Map.of("testCode", testCode, "mode", mode.name()));
        return response(form);
    }

    @Transactional
    public FormInstanceResponse submitAnswers(Doctor doctor, UUID formInstanceId, SubmitAnswersRequest request) {
        FormInstance form = formService.getById(formInstanceId);
        for (AnswerItem item : request.answers()) {
            upsertAnswer(form, item);
        }
        // becoming the handler when picking up work
        form.setCurrentHandler(doctor);
        formService.save(form);
        auditService.log(doctor.getId(), "ANSWER", "form_instance", form.getId(),
                Map.of("count", request.answers().size()));
        return response(form);
    }

    private void upsertAnswer(FormInstance form, AnswerItem item) {
        Question question = questionService.getById(item.questionId());
        if (!question.getTestDefinition().getId().equals(form.getTestDefinition().getId())) {
            throw new BadRequestException("Question " + question.getCode() + " does not belong to this form's test");
        }
        validator.validate(question, item);

        Answer answer = null;
        if (item.clientUuid() != null) {
            answer = answerService.findByClientUuid(item.clientUuid()).orElse(null);
        }
        if (answer == null) {
            answer = answerService.findByFormInstanceIdAndQuestionId(form.getId(), question.getId())
                    .orElseGet(Answer::new);
        }
        answer.setFormInstance(form);
        answer.setQuestion(question);
        answer.setOptionIds(item.optionIds());
        answer.setTextValue(item.textValue());
        answer.setNumValue(item.numValue());
        answer.setScaleValue(item.scaleValue());
        answer.setMedia(resolveMedia(item.mediaId()));
        answer.setAnsweredAt(Instant.now());
        if (answer.getClientUuid() == null) {
            answer.setClientUuid(item.clientUuid());
        }
        answerService.save(answer);
    }

    private MediaObject resolveMedia(UUID mediaId) {
        return mediaId == null ? null : mediaService.getById(mediaId);
    }

    @Transactional
    public FormInstanceResponse complete(Doctor doctor, UUID formInstanceId, CompleteFormRequest request) {
        FormInstance form = formService.getById(formInstanceId);
        if (request != null && request.paperScore() != null) {
            form.setPaperScore(request.paperScore());
        }
        form.setStatus(FormStatus.COMPLETE);
        form.setCompletedAt(Instant.now());
        form.setCurrentHandler(doctor);
        formService.save(form);
        auditService.log(doctor.getId(), "COMPLETE_FORM", "form_instance", form.getId(), null);
        return response(form);
    }

    @Transactional
    public FormInstanceResponse handoff(Doctor doctor, UUID formInstanceId, HandoffRequest request) {
        FormInstance form = formService.getById(formInstanceId);
        Doctor target = doctorService.getById(request.toDoctorId());
        UUID from = form.getCurrentHandler() != null ? form.getCurrentHandler().getId() : null;
        form.setCurrentHandler(target);
        formService.save(form);
        auditService.log(doctor.getId(), "HANDOFF", "form_instance", form.getId(),
                Map.of("from", String.valueOf(from), "to", target.getId().toString()));
        return response(form);
    }

    @Transactional(readOnly = true)
    public FormInstanceResponse get(UUID formInstanceId) {
        return response(formService.getById(formInstanceId));
    }

    private FormInstanceResponse response(FormInstance form) {
        return Mappers.formInstance(form, answerService.findByFormInstanceId(form.getId()));
    }
}
