package com.kyrpark.questionnaire.validation;

/** Multi-line free text. */
public record TextValidation(
        Integer minLength,
        Integer maxLength,
        Integer maxWords) implements Validation {
}
