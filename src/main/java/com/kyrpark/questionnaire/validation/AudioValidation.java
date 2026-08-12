package com.kyrpark.questionnaire.validation;

import java.util.List;

/**
 * Uploaded audio. {@code maxDurationSeconds} is enforced by the client at capture
 * time only - Media stores no duration, so the server cannot re-check it.
 */
public record AudioValidation(
        Long maxSizeBytes,
        List<String> allowedMimeTypes,
        Integer maxDurationSeconds) implements MediaValidation {
}
