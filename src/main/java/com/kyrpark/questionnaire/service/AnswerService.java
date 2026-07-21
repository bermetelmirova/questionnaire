package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.repository.AnswerRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Repository operations for {@link Answer}. */
@Service
public class AnswerService {

    private final AnswerRepository repository;

    public AnswerService(AnswerRepository repository) {
        this.repository = repository;
    }

    public Answer save(Answer answer) {
        return repository.save(answer);
    }

    public Optional<Answer> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }

    public Optional<Answer> findByFormInstanceIdAndQuestionId(UUID formInstanceId, UUID questionId) {
        return repository.findByFormInstanceIdAndQuestionId(formInstanceId, questionId);
    }

    public List<Answer> findByFormInstanceId(UUID formInstanceId) {
        return repository.findByFormInstanceId(formInstanceId);
    }
}
