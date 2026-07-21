package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Doctor;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    Optional<Doctor> findByDoctorCode(String doctorCode);

    boolean existsByDoctorCode(String doctorCode);
}
