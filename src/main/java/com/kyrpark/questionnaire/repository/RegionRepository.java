package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Region;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegionRepository extends JpaRepository<Region, UUID> {
}
