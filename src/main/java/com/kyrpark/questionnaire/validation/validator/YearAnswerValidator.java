package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.YearValidation;
import java.time.Year;
import org.springframework.stereotype.Component;

@Component
public class YearAnswerValidator extends AbstractAnswerValidator<YearValidation> {

    public YearAnswerValidator() {
        super(YearValidation.class);
    }

    @Override
    public QuestionType supports() {
        return QuestionType.YEAR;
    }

    @Override
    protected void doValidate(Question question, Answer answer, YearValidation validation) {
        int year;
        try {
            year = Integer.parseInt(answer.getValue().trim());
        } catch (NumberFormatException e) {
            reject(question, "is not a valid year: " + answer.getValue());
            return;
        }
        if (validation.min() != null && year < validation.min()) {
            reject(question, "must not be earlier than " + validation.min());
        }
        if (validation.max() != null && year > validation.max()) {
            reject(question, "must not be later than " + validation.max());
        }
        if (Boolean.TRUE.equals(validation.forbidFuture()) && year > Year.now().getValue()) {
            reject(question, "must not be in the future");
        }
    }
}
