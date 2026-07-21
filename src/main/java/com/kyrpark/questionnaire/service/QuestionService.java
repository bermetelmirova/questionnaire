package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Question;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.QuestionRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Repository operations for {@link Question}. */
@Service
public class QuestionService {

    private final QuestionRepository repository;

    public QuestionService(QuestionRepository repository) {
        this.repository = repository;
    }

    public Question getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Question not found: " + id));
    }
}
