package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Family;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FamilyRepository extends JpaRepository<Family, UUID> {

    Optional<Family> findByClientUuid(UUID clientUuid);

    Optional<Family> findByFamId(String famId);
}
