package com.kyrpark.questionnaire.dto;

import com.kyrpark.questionnaire.enums.MediaKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public final class MediaDtos {

    private MediaDtos() {
    }

    /** Ask the server for a presigned PUT URL to upload a binary directly to MinIO. */
    public record PresignRequest(
            @NotNull MediaKind kind,
            String mime,
            String filename) {
    }

    public record PresignResponse(
            UUID mediaId,
            String bucket,
            String objectKey,
            String uploadUrl,
            Instant expiresAt) {
    }

    /** Register/confirm metadata after the direct upload completed. */
    public record ConfirmMediaRequest(
            @NotBlank String objectKey,
            String mime,
            Long sizeBytes,
            String sha256,
            Instant capturedAt) {
    }

    public record MediaResponse(
            UUID id,
            String bucket,
            String objectKey,
            String url,
            String mime,
            Long sizeBytes,
            String sha256,
            MediaKind kind,
            boolean confirmed,
            Instant capturedAt) {
    }
}
