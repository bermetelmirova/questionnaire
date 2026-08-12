package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Clinic;
import java.util.List;
import java.util.UUID;

public interface ClinicService {

    Clinic getById(UUID id);

    List<Clinic> findAll();

    Clinic save(Clinic clinic);
}