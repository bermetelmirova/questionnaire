package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.PhotoValidation;
import org.springframework.stereotype.Component;

@Component
public class PhotoAnswerValidator extends AbstractMediaAnswerValidator<PhotoValidation> {

    public PhotoAnswerValidator() {
        super(PhotoValidation.class);
    }

    @Override
    public QuestionType supports() {
        return QuestionType.PHOTO;
    }
}
