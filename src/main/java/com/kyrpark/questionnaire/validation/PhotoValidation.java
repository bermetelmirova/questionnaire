package com.kyrpark.questionnaire.validation;

import java.util.List;

/** Uploaded image. */
public record PhotoValidation(
        Long maxSizeBytes,
        List<String> allowedMimeTypes) implements MediaValidation {
}
