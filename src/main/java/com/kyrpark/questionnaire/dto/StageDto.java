package com.kyrpark.questionnaire.dto;

import java.util.List;
import java.util.UUID;

public record StageDto(
        UUID id,
        String code,
        int sortIndex,
        String title,
        List<QuestionDto> questions) {
}