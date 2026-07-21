package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.TestDefinition;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.TestDefinitionRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Repository operations for {@link TestDefinition}. */
@Service
public class TestDefinitionService {

    private final TestDefinitionRepository repository;

    public TestDefinitionService(TestDefinitionRepository repository) {
        this.repository = repository;
    }

    public TestDefinition getByCode(String code) {
        return repository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Test not found: " + code));
    }

    public List<TestDefinition> findAll() {
        return repository.findAll();
    }
}
