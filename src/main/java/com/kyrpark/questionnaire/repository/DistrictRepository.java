package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.District;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistrictRepository extends JpaRepository<District, UUID> {
}
