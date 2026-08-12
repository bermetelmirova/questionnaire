package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.Answer;
import com.kyrpark.questionnaire.repository.AnswerRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.kyrpark.questionnaire.service.AnswerService;
import org.springframework.stereotype.Service;

@Service
public class AnswerServiceImpl implements AnswerService {

    private final AnswerRepository repository;

    public AnswerServiceImpl(AnswerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Answer save(Answer answer) {
        return repository.save(answer);
    }

    @Override
    public Optional<Answer> findByFormInstanceIdAndQuestionId(UUID formInstanceId, UUID questionId) {
        return repository.findByFormInstanceIdAndQuestionId(formInstanceId, questionId);
    }

    @Override
    public List<Answer> findByFormInstanceId(UUID formInstanceId) {
        return repository.findByFormInstanceId(formInstanceId);
    }
}