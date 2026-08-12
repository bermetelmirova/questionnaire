package com.kyrpark.questionnaire.validation;

/** Four-digit year. */
public record YearValidation(
        Integer min,
        Integer max,
        Boolean forbidFuture) implements Validation {
}
