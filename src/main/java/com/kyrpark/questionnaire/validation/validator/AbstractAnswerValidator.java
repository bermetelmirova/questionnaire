package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.exception.ApiExceptions.BadRequestException;
import com.kyrpark.questionnaire.validation.Validation;

/**
 * Unwraps the question's {@link Validation} to the concrete record this validator
 * understands, so subclasses never cast. A question with no validation is
 * unconstrained; a question carrying the wrong record is a catalog bug, not bad input.
 */
public abstract class AbstractAnswerValidator<V extends Validation> implements AnswerValidator {

    private final Class<V> validationType;

    protected AbstractAnswerValidator(Class<V> validationType) {
        this.validationType = validationType;
    }

    @Override
    public final void validate(Question question, Answer answer) {
        Validation validation = question.getValidation();
        if (validation == null) {
            return;
        }
        if (!validationType.isInstance(validation)) {
            throw new IllegalStateException("Question " + question.getCode() + " is " + supports()
                    + " but carries " + validation.getClass().getSimpleName());
        }
        doValidate(question, answer, validationType.cast(validation));
    }

    protected abstract void doValidate(Question question, Answer answer, V validation);

    protected static void reject(Question question, String message) {
        throw new BadRequestException("Question " + question.getCode() + ": " + message);
    }
}
