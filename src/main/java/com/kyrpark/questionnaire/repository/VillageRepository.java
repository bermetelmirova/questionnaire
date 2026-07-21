package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Village;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VillageRepository extends JpaRepository<Village, UUID> {
}
