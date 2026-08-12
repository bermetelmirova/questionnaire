package com.kyrpark.questionnaire.validation;

import java.util.List;

/** Constraints shared by every uploaded-file question (photo / video / audio). */
public sealed interface MediaValidation extends Validation
        permits PhotoValidation, VideoValidation, AudioValidation {

    Long maxSizeBytes();

    List<String> allowedMimeTypes();
}
