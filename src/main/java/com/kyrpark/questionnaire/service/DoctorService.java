package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.DoctorRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Repository operations for {@link Doctor}. */
@Service
public class DoctorService {

    private final DoctorRepository repository;

    public DoctorService(DoctorRepository repository) {
        this.repository = repository;
    }

    public Optional<Doctor> findByDoctorCode(String doctorCode) {
        return repository.findByDoctorCode(doctorCode);
    }

    public boolean existsByDoctorCode(String doctorCode) {
        return repository.existsByDoctorCode(doctorCode);
    }

    public Doctor getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Doctor not found: " + id));
    }

    public List<Doctor> findAll() {
        return repository.findAll();
    }

    public Doctor save(Doctor doctor) {
        return repository.save(doctor);
    }
}
