package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Clinic;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClinicRepository extends JpaRepository<Clinic, UUID> {

    Optional<Clinic> findByCode(String code);
}
