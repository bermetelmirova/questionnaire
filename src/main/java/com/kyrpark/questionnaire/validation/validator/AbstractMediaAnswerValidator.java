package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Media;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.validation.MediaValidation;

/** Size and MIME checks shared by the photo / video / audio validators. */
public abstract class AbstractMediaAnswerValidator<V extends MediaValidation>
        extends AbstractAnswerValidator<V> {

    protected AbstractMediaAnswerValidator(Class<V> validationType) {
        super(validationType);
    }

    @Override
    protected void doValidate(Question question, Answer answer, V validation) {
        Media media = answer.getMedia();
        Long size = media.getSizeBytes();
        if (validation.maxSizeBytes() != null && size != null && size > validation.maxSizeBytes()) {
            reject(question, "file is " + size + " bytes, limit is " + validation.maxSizeBytes());
        }
        var allowed = validation.allowedMimeTypes();
        if (allowed != null && !allowed.isEmpty() && !allowed.contains(media.getMime())) {
            reject(question, "type " + media.getMime() + " is not one of " + allowed);
        }
    }
}
