package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.TextValidation;
import org.springframework.stereotype.Component;

@Component
public class TextAnswerValidator extends AbstractAnswerValidator<TextValidation> {

    public TextAnswerValidator() {
        super(TextValidation.class);
    }

    @Override
    public QuestionType supports() {
        return QuestionType.TEXT;
    }

    @Override
    protected void doValidate(Question question, Answer answer, TextValidation validation) {
        String value = answer.getValue();
        if (validation.minLength() != null && value.length() < validation.minLength()) {
            reject(question, "must be at least " + validation.minLength() + " characters");
        }
        if (validation.maxLength() != null && value.length() > validation.maxLength()) {
            reject(question, "must be at most " + validation.maxLength() + " characters");
        }
        if (validation.maxWords() != null) {
            int words = value.trim().split("\\s+").length;
            if (words > validation.maxWords()) {
                reject(question, "must be at most " + validation.maxWords() + " words");
            }
        }
    }
}
