package com.kyrpark.questionnaire.mapper;

import com.kyrpark.questionnaire.dto.FormDtos.AnswerResponse;
import com.kyrpark.questionnaire.dto.FormDtos.FormInstanceResponse;
import com.kyrpark.questionnaire.dto.MediaDtos.MediaResponse;
import com.kyrpark.questionnaire.dto.PatientDtos.PatientResponse;
import com.kyrpark.questionnaire.dto.SessionDtos.SessionResponse;
import com.kyrpark.questionnaire.dto.SessionDtos.UploadResponse;
import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.FormInstance;
import com.kyrpark.questionnaire.entity.FormSession;
import com.kyrpark.questionnaire.entity.MediaObject;
import com.kyrpark.questionnaire.entity.Patient;
import com.kyrpark.questionnaire.entity.PatientUpload;
import java.util.List;

/** Entity -> response DTO conversions shared across facades. */
public final class Mappers {

    private Mappers() {
    }

    public static PatientResponse patient(Patient p) {
        return new PatientResponse(
                p.getId(),
                p.getAnonId(),
                p.getClinic() != null ? p.getClinic().getId() : null,
                p.getCreatedByDoctor() != null ? p.getCreatedByDoctor().getId() : null,
                p.getCurrentHandler() != null ? p.getCurrentHandler().getId() : null,
                p.getFamily() != null ? p.getFamily().getId() : null,
                p.getClientUuid(),
                p.getCreatedAt(),
                p.getUpdatedAt());
    }

    public static AnswerResponse answer(Answer a) {
        return new AnswerResponse(
                a.getId(),
                a.getQuestion().getId(),
                a.getOptionIds(),
                a.getTextValue(),
                a.getNumValue(),
                a.getScaleValue(),
                a.getMedia() != null ? a.getMedia().getId() : null,
                a.getAnsweredAt());
    }

    public static FormInstanceResponse formInstance(FormInstance f, List<Answer> answers) {
        return new FormInstanceResponse(
                f.getId(),
                f.getPatient().getId(),
                f.getTestDefinition().getCode(),
                f.getClinic() != null ? f.getClinic().getId() : null,
                f.getStatus(),
                f.getMode(),
                f.getPaperScore(),
                f.getCreatedBy() != null ? f.getCreatedBy().getId() : null,
                f.getCurrentHandler() != null ? f.getCurrentHandler().getId() : null,
                f.getClientUuid(),
                f.getCreatedAt(),
                f.getUpdatedAt(),
                f.getCompletedAt(),
                answers.stream().map(Mappers::answer).toList());
    }

    public static MediaResponse media(MediaObject m) {
        return new MediaResponse(
                m.getId(),
                m.getBucket(),
                m.getObjectKey(),
                m.getUrl(),
                m.getMime(),
                m.getSizeBytes(),
                m.getSha256(),
                m.getKind(),
                m.isConfirmed(),
                m.getCapturedAt());
    }

    public static SessionResponse session(FormSession s) {
        return new SessionResponse(
                s.getId(),
                s.getPatient().getId(),
                s.getFormInstance() != null ? s.getFormInstance().getId() : null,
                s.getDoctor().getId(),
                s.getStartedAt(),
                s.getEndedAt(),
                s.getAudioMedia() != null ? s.getAudioMedia().getId() : null,
                s.getClientUuid());
    }

    public static UploadResponse upload(PatientUpload u) {
        return new UploadResponse(
                u.getId(),
                u.getPatient().getId(),
                u.getMedia().getId(),
                u.getNote(),
                u.getClientUuid());
    }
}
