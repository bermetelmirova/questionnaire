package com.kyrpark.questionnaire.dto;

import java.util.UUID;


public record QuestionOptionDto(
        UUID id,
        int orderIndex,
        String value,
        String label) {
}