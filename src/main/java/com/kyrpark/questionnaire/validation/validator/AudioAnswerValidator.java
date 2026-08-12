package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.AudioValidation;
import org.springframework.stereotype.Component;

@Component
public class AudioAnswerValidator extends AbstractMediaAnswerValidator<AudioValidation> {

    public AudioAnswerValidator() {
        super(AudioValidation.class);
    }

    @Override
    public QuestionType supports() {
        return QuestionType.AUDIO;
    }
}
