package com.kyrpark.questionnaire.validation.validator;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.enums.QuestionType;

/** Checks one answer against the constraints of the question type it supports. */
public interface AnswerValidator {

    QuestionType supports();

    void validate(Question question, Answer answer);
}
