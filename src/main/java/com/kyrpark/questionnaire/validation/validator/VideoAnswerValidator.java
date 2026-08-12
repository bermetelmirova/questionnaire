package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.VideoValidation;
import org.springframework.stereotype.Component;

@Component
public class VideoAnswerValidator extends AbstractMediaAnswerValidator<VideoValidation> {

    public VideoAnswerValidator() {
        super(VideoValidation.class);
    }

    @Override
    public QuestionType supports() {
        return QuestionType.VIDEO;
    }
}
