package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.NumericValidation;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class NumericAnswerValidator extends AbstractAnswerValidator<NumericValidation> {

    public NumericAnswerValidator() {
        super(NumericValidation.class);
    }

    @Override
    public QuestionType supports() {
        return QuestionType.NUMERIC;
    }

    @Override
    protected void doValidate(Question question, Answer answer, NumericValidation validation) {
        BigDecimal value;
        try {
            value = new BigDecimal(answer.getValue().trim());
        } catch (NumberFormatException e) {
            reject(question, "is not a number: " + answer.getValue());
            return;
        }
        if (validation.min() != null && value.compareTo(validation.min()) < 0) {
            reject(question, "must be at least " + validation.min());
        }
        if (validation.max() != null && value.compareTo(validation.max()) > 0) {
            reject(question, "must be at most " + validation.max());
        }
        if (Boolean.TRUE.equals(validation.integerOnly()) && value.stripTrailingZeros().scale() > 0) {
            reject(question, "must be a whole number");
        }
        if (validation.maxScale() != null && value.stripTrailingZeros().scale() > validation.maxScale()) {
            reject(question, "must have at most " + validation.maxScale() + " decimal places");
        }
    }
}
