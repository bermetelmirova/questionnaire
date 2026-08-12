package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.exception.ApiExceptions.BadRequestException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Single entry point for answer validation: enforces required-ness, then hands the
 * answer to the validator registered for its question type. Question types with no
 * registered validator (the choice families) pass the required check and nothing else.
 */
@Component
public class AnswerValidatorRegistry {

    private final Map<QuestionType, AnswerValidator> byType;

    public AnswerValidatorRegistry(List<AnswerValidator> validators) {
        this.byType = validators.stream()
                .collect(Collectors.toUnmodifiableMap(AnswerValidator::supports, Function.identity()));
    }

    public void validate(Question question, Answer answer) {
        if (isBlank(question, answer)) {
            if (question.isRequired()) {
                throw new BadRequestException("Question " + question.getCode() + " is required");
            }
            return;
        }
        AnswerValidator validator = byType.get(question.getType());
        if (validator != null) {
            validator.validate(question, answer);
        }
    }

    /** An answer is blank when the slot its question type reads from carries nothing. */
    private static boolean isBlank(Question question, Answer answer) {
        return switch (question.getType()) {
            case SINGLE_CHOICE, MULTI_CHOICE ->
                    answer.getOptionIds() == null || answer.getOptionIds().isEmpty();
            case PHOTO, VIDEO, AUDIO ->
                    answer.getMedia() == null;
            case TEXT, STRING, YEAR, NUMERIC, DATE ->
                    answer.getValue() == null || answer.getValue().isBlank();
        };
    }
}
