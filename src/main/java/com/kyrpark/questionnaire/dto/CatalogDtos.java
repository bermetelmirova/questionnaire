package com.kyrpark.questionnaire.dto;

import com.kyrpark.questionnaire.enums.Lang;
import com.kyrpark.questionnaire.enums.QuestionType;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class CatalogDtos {

    private CatalogDtos() {
    }

    public record CatalogResponse(String version, List<TestDto> tests) {
    }

    public record TestDto(
            UUID id,
            String code,
            String name,
            int version,
            boolean interactive,
            boolean supportsPaperMode,
            boolean repeatable,
            List<QuestionDto> questions) {
    }

    public record QuestionDto(
            UUID id,
            String code,
            int orderIndex,
            QuestionType type,
            boolean acceptsMedia,
            boolean required,
            Map<String, Object> validation,
            List<TranslationDto> translations,
            List<OptionDto> options) {
    }

    public record TranslationDto(Lang lang, String prompt, String helpText) {
    }

    public record OptionDto(UUID id, int orderIndex, String value, List<OptionTranslationDto> translations) {
    }

    public record OptionTranslationDto(Lang lang, String label) {
    }
}
