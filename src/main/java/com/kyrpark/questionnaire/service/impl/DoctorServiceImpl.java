package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.DoctorRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.kyrpark.questionnaire.service.DoctorService;
import org.springframework.stereotype.Service;

@Service
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository repository;

    public DoctorServiceImpl(DoctorRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Doctor> findByDoctorCode(String doctorCode) {
        return repository.findByDoctorCode(doctorCode);
    }

    @Override
    public boolean existsByDoctorCode(String doctorCode) {
        return repository.existsByDoctorCode(doctorCode);
    }

    @Override
    public Doctor getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Doctor not found: " + id));
    }

    @Override
    public List<Doctor> findAll() {
        return repository.findAll();
    }

    @Override
    public Doctor save(Doctor doctor) {
        return repository.save(doctor);
    }
}