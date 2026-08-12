package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.DateValidation;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.stereotype.Component;

@Component
public class DateAnswerValidator extends AbstractAnswerValidator<DateValidation> {

    public DateAnswerValidator() {
        super(DateValidation.class);
    }

    @Override
    public QuestionType supports() {
        return QuestionType.DATE;
    }

    @Override
    protected void doValidate(Question question, Answer answer, DateValidation validation) {
        LocalDate value;
        try {
            value = LocalDate.parse(answer.getValue().trim());
        } catch (DateTimeParseException e) {
            reject(question, "is not an ISO-8601 date: " + answer.getValue());
            return;
        }
        if (validation.min() != null && value.isBefore(validation.min())) {
            reject(question, "must not be earlier than " + validation.min());
        }
        if (validation.max() != null && value.isAfter(validation.max())) {
            reject(question, "must not be later than " + validation.max());
        }
        LocalDate today = LocalDate.now();
        if (Boolean.TRUE.equals(validation.forbidFuture()) && value.isAfter(today)) {
            reject(question, "must not be in the future");
        }
        if (Boolean.TRUE.equals(validation.forbidPast()) && value.isBefore(today)) {
            reject(question, "must not be in the past");
        }
    }
}
