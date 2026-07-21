package com.kyrpark.questionnaire.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public final class SessionDtos {

    private SessionDtos() {
    }

    public record CreateSessionRequest(
            UUID clientUuid,
            @NotNull UUID patientId,
            UUID formInstanceId,
            Instant startedAt) {
    }

    public record AttachAudioRequest(
            @NotNull UUID audioMediaId,
            Instant endedAt) {
    }

    public record SessionResponse(
            UUID id,
            UUID patientId,
            UUID formInstanceId,
            UUID doctorId,
            Instant startedAt,
            Instant endedAt,
            UUID audioMediaId,
            UUID clientUuid) {
    }

    public record CreateUploadRequest(
            UUID clientUuid,
            @NotNull UUID mediaId,
            String note) {
    }

    public record UploadResponse(
            UUID id,
            UUID patientId,
            UUID mediaId,
            String note,
            UUID clientUuid) {
    }
}
