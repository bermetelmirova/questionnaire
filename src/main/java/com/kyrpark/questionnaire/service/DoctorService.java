package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Doctor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorService {

    Optional<Doctor> findByDoctorCode(String doctorCode);

    boolean existsByDoctorCode(String doctorCode);

    Doctor getById(UUID id);

    List<Doctor> findAll();

    Doctor save(Doctor doctor);
}