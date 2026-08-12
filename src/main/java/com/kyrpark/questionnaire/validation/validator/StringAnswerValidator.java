package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.StringValidation;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class StringAnswerValidator extends AbstractAnswerValidator<StringValidation> {

    public StringAnswerValidator() {
        super(StringValidation.class);
    }

    @Override
    public QuestionType supports() {
        return QuestionType.STRING;
    }

    @Override
    protected void doValidate(Question question, Answer answer, StringValidation validation) {
        String value = answer.getValue();
        if (validation.minLength() != null && value.length() < validation.minLength()) {
            reject(question, "must be at least " + validation.minLength() + " characters");
        }
        if (validation.maxLength() != null && value.length() > validation.maxLength()) {
            reject(question, "must be at most " + validation.maxLength() + " characters");
        }
        if (validation.pattern() != null && !Pattern.matches(validation.pattern(), value)) {
            reject(question, "does not match " + validation.pattern());
        }
    }
}
