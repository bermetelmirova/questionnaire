package com.kyrpark.questionnaire.dto.sync;

import com.kyrpark.questionnaire.enums.FormMode;
import com.kyrpark.questionnaire.enums.FormStatus;
import com.kyrpark.questionnaire.enums.MediaKind;
import com.kyrpark.questionnaire.enums.SyncItemStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Air-sync contract. Offline-created rows reference their parents by client_uuid
 * (server ids do not exist offline). Everything is upserted idempotently by
 * client_uuid; conflicts are resolved last-write-wins by updatedAt.
 */
public final class SyncDtos {

    private SyncDtos() {
    }

    public record SyncRequest(
            List<PatientSync> patients,
            List<MediaSync> media,
            List<FormInstanceSync> formInstances,
            List<AnswerSync> answers,
            List<SessionSync> sessions,
            List<UploadSync> uploads) {
    }

    public record PatientSync(
            UUID clientUuid,
            String anonId,
            UUID familyClientUuid,
            String famId,
            Instant updatedAt) {
    }

    public record MediaSync(
            UUID clientUuid,
            String bucket,
            String objectKey,
            String mime,
            Long sizeBytes,
            String sha256,
            MediaKind kind,
            Instant capturedAt,
            Instant updatedAt) {
    }

    public record FormInstanceSync(
            UUID clientUuid,
            UUID patientClientUuid,
            String testCode,
            FormMode mode,
            FormStatus status,
            BigDecimal paperScore,
            Instant completedAt,
            Instant updatedAt) {
    }

    public record AnswerSync(
            UUID clientUuid,
            UUID formInstanceClientUuid,
            UUID questionId,
            List<UUID> optionIds,
            String textValue,
            BigDecimal numValue,
            Integer scaleValue,
            UUID mediaClientUuid,
            Instant answeredAt,
            Instant updatedAt) {
    }

    public record SessionSync(
            UUID clientUuid,
            UUID patientClientUuid,
            UUID formInstanceClientUuid,
            UUID audioMediaClientUuid,
            Instant startedAt,
            Instant endedAt,
            Instant updatedAt) {
    }

    public record UploadSync(
            UUID clientUuid,
            UUID patientClientUuid,
            UUID mediaClientUuid,
            String note,
            Instant updatedAt) {
    }

    // ---- Response ----------------------------------------------------------

    public record SyncItemResult(
            UUID clientUuid,
            UUID serverId,
            SyncItemStatus status,
            String message) {
    }

    public record SyncResponse(
            UUID batchId,
            int accepted,
            int conflict,
            int error,
            List<SyncItemResult> patients,
            List<SyncItemResult> media,
            List<SyncItemResult> formInstances,
            List<SyncItemResult> answers,
            List<SyncItemResult> sessions,
            List<SyncItemResult> uploads) {
    }
}
