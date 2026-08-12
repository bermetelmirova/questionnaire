package com.kyrpark.questionnaire.validation;

import java.time.LocalDate;

/** ISO-8601 date (yyyy-MM-dd). */
public record DateValidation(
        LocalDate min,
        LocalDate max,
        Boolean forbidFuture,
        Boolean forbidPast) implements Validation {
}
