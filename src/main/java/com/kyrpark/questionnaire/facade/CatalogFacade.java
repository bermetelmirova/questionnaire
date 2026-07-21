package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.dto.CatalogDtos.CatalogResponse;
import com.kyrpark.questionnaire.dto.CatalogDtos.OptionDto;
import com.kyrpark.questionnaire.dto.CatalogDtos.OptionTranslationDto;
import com.kyrpark.questionnaire.dto.CatalogDtos.QuestionDto;
import com.kyrpark.questionnaire.dto.CatalogDtos.TestDto;
import com.kyrpark.questionnaire.dto.CatalogDtos.TranslationDto;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.entity.QuestionOption;
import com.kyrpark.questionnaire.entity.TestDefinition;
import com.kyrpark.questionnaire.service.TestDefinitionService;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/** Builds the versioned test catalog for the client to render forms. */
@Component
public class CatalogFacade {

    private final TestDefinitionService testService;
    private final ObjectMapper objectMapper;

    public CatalogFacade(TestDefinitionService testService, ObjectMapper objectMapper) {
        this.testService = testService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public CatalogResponse buildCatalog() {
        List<TestDto> tests = testService.findAll().stream()
                .sorted(Comparator.comparing(TestDefinition::getCode))
                .map(this::toTestDto)
                .toList();
        CatalogResponse withoutVersion = new CatalogResponse("", tests);
        String version = EtagUtil.contentHash(objectMapper, withoutVersion);
        return new CatalogResponse(version, tests);
    }

    private TestDto toTestDto(TestDefinition t) {
        List<QuestionDto> questions = t.getQuestions().stream()
                .sorted(Comparator.comparingInt(Question::getOrderIndex))
                .map(this::toQuestionDto)
                .toList();
        return new TestDto(t.getId(), t.getCode(), t.getName(), t.getVersion(),
                t.isInteractive(), t.isSupportsPaperMode(), t.isRepeatable(), questions);
    }

    private QuestionDto toQuestionDto(Question q) {
        List<TranslationDto> translations = q.getTranslations().stream()
                .map(tr -> new TranslationDto(tr.getLang(), tr.getPrompt(), tr.getHelpText()))
                .toList();
        List<OptionDto> options = q.getOptions().stream()
                .sorted(Comparator.comparingInt(QuestionOption::getOrderIndex))
                .map(this::toOptionDto)
                .toList();
        return new QuestionDto(q.getId(), q.getCode(), q.getOrderIndex(), q.getType(),
                q.isAcceptsMedia(), q.isRequired(), q.getValidation(), translations, options);
    }

    private OptionDto toOptionDto(QuestionOption o) {
        List<OptionTranslationDto> translations = o.getTranslations().stream()
                .map(tr -> new OptionTranslationDto(tr.getLang(), tr.getLabel()))
                .toList();
        return new OptionDto(o.getId(), o.getOrderIndex(), o.getValue(), translations);
    }
}
