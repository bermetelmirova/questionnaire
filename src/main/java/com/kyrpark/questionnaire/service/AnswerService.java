package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Answer;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnswerService {

    Answer save(Answer answer);

    Optional<Answer> findByFormInstanceIdAndQuestionId(UUID formInstanceId, UUID questionId);

    List<Answer> findByFormInstanceId(UUID formInstanceId);
}