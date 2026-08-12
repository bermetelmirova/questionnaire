package com.kyrpark.questionnaire.dto;

import java.util.List;
import java.util.UUID;

public record QuestionnaireDto(
        UUID id,
        String code,
        String name,
        int version,
        List<StageDto> stages) {
}