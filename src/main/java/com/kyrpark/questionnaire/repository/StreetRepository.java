package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Street;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StreetRepository extends JpaRepository<Street, UUID> {
}
