package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.FormInstance;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface FormInstanceService {

    FormInstance save(FormInstance form);

    FormInstance getById(UUID id);

    List<FormInstance> findChangedSince(Instant since);
}