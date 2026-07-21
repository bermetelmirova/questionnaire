package com.kyrpark.questionnaire.dto;

import com.kyrpark.questionnaire.enums.FormMode;
import com.kyrpark.questionnaire.enums.FormStatus;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class FormDtos {

    private FormDtos() {
    }

    public record StartFormRequest(
            UUID clientUuid,
            FormMode mode,
            BigDecimal paperScore) {
    }

    /** A single answer payload; exactly one value shape is expected per question type. */
    public record AnswerItem(
            UUID clientUuid,
            @NotNull UUID questionId,
            List<UUID> optionIds,
            String textValue,
            BigDecimal numValue,
            Integer scaleValue,
            UUID mediaId) {
    }

    public record SubmitAnswersRequest(@NotEmpty List<AnswerItem> answers) {
    }

    public record CompleteFormRequest(BigDecimal paperScore) {
    }

    public record HandoffRequest(@NotNull UUID toDoctorId) {
    }

    public record AnswerResponse(
            UUID id,
            UUID questionId,
            List<UUID> optionIds,
            String textValue,
            BigDecimal numValue,
            Integer scaleValue,
            UUID mediaId,
            Instant answeredAt) {
    }

    public record FormInstanceResponse(
            UUID id,
            UUID patientId,
            String testCode,
            UUID clinicId,
            FormStatus status,
            FormMode mode,
            BigDecimal paperScore,
            UUID createdBy,
            UUID currentHandlerId,
            UUID clientUuid,
            Instant createdAt,
            Instant updatedAt,
            Instant completedAt,
            List<AnswerResponse> answers) {
    }
}
