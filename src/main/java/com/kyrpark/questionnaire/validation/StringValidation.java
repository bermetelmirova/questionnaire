package com.kyrpark.questionnaire.validation;

/** Single-line string; {@code pattern} is a java.util.regex expression. */
public record StringValidation(
        Integer minLength,
        Integer maxLength,
        String pattern) implements Validation {
}
