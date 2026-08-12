package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Family;
import java.util.Optional;
import java.util.UUID;

public interface FamilyService {

    Family getById(UUID id);

    Optional<Family> findByFamId(String famId);

    Optional<Family> findByClientUuid(UUID clientUuid);

    Family save(Family family);
}