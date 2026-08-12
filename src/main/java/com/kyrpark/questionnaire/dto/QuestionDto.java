package com.kyrpark.questionnaire.dto;

import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.Validation;
import java.util.List;
import java.util.UUID;

public record QuestionDto(
        UUID id,
        String code,
        int sortIndex,
        boolean required,
        QuestionType type,
        String label,
        Validation validation,
        List<QuestionOptionDto> options) {
}