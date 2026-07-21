package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.dto.FormDtos.AnswerItem;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.exception.ApiExceptions.BadRequestException;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Validates an answer against its question type and the question's validation_json
 * (e.g. {"min":1,"max":99,"integer":true,"required":true,"maxLength":500}).
 */
@Component
public class AnswerValidator {

    public void validate(Question question, AnswerItem item) {
        Map<String, Object> rules = question.getValidation();
        boolean required = question.isRequired() || asBool(rules, "required");

        switch (question.getType()) {
            case SINGLE_CHOICE, YES_NO -> {
                int count = item.optionIds() == null ? 0 : item.optionIds().size();
                if (required && count == 0) {
                    throw fail(question, "an option is required");
                }
                if (count > 1) {
                    throw fail(question, "expects at most one option");
                }
            }
            case MULTI_CHOICE -> {
                int count = item.optionIds() == null ? 0 : item.optionIds().size();
                if (required && count == 0) {
                    throw fail(question, "at least one option is required");
                }
            }
            case TEXT -> validateText(question, item, rules, required);
            case NUMBER, SCALE -> validateNumeric(question, item, rules, required);
            case MEDIA -> {
                if (required && item.mediaId() == null) {
                    throw fail(question, "a media reference is required");
                }
            }
            default -> {
                // no extra constraints
            }
        }
    }

    private void validateText(Question q, AnswerItem item, Map<String, Object> rules, boolean required) {
        String text = item.textValue();
        if (required && (text == null || text.isBlank())) {
            throw fail(q, "text is required");
        }
        if (text != null) {
            Integer min = asInt(rules, "minLength");
            Integer max = asInt(rules, "maxLength");
            if (min != null && text.length() < min) {
                throw fail(q, "text shorter than minLength " + min);
            }
            if (max != null && text.length() > max) {
                throw fail(q, "text longer than maxLength " + max);
            }
        }
    }

    private void validateNumeric(Question q, AnswerItem item, Map<String, Object> rules, boolean required) {
        BigDecimal value = item.numValue();
        if (value == null && item.scaleValue() != null) {
            value = BigDecimal.valueOf(item.scaleValue());
        }
        if (value == null) {
            if (required) {
                throw fail(q, "a numeric value is required");
            }
            return;
        }
        if (asBool(rules, "integer") && value.stripTrailingZeros().scale() > 0) {
            throw fail(q, "value must be an integer");
        }
        Number min = asNumber(rules, "min");
        Number max = asNumber(rules, "max");
        if (min != null && value.compareTo(new BigDecimal(min.toString())) < 0) {
            throw fail(q, "value below min " + min);
        }
        if (max != null && value.compareTo(new BigDecimal(max.toString())) > 0) {
            throw fail(q, "value above max " + max);
        }
    }

    private BadRequestException fail(Question q, String why) {
        return new BadRequestException("Question " + q.getCode() + ": " + why);
    }

    private boolean asBool(Map<String, Object> rules, String key) {
        return rules != null && Boolean.TRUE.equals(rules.get(key));
    }

    private Integer asInt(Map<String, Object> rules, String key) {
        Number n = asNumber(rules, key);
        return n == null ? null : n.intValue();
    }

    private Number asNumber(Map<String, Object> rules, String key) {
        if (rules == null) {
            return null;
        }
        Object v = rules.get(key);
        return v instanceof Number number ? number : null;
    }
}
