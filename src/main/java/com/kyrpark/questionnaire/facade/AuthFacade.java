package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.dto.AuthDtos.DoctorProfile;
import com.kyrpark.questionnaire.dto.AuthDtos.LoginRequest;
import com.kyrpark.questionnaire.dto.AuthDtos.LoginResponse;
import com.kyrpark.questionnaire.entity.Clinic;
import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.exception.ApiExceptions.UnauthorizedException;
import com.kyrpark.questionnaire.security.JwtService;
import com.kyrpark.questionnaire.service.AuditService;
import com.kyrpark.questionnaire.service.ClinicService;
import com.kyrpark.questionnaire.service.DoctorService;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Authentication + clinic selection logic. */
@Component
public class AuthFacade {

    private final DoctorService doctorService;
    private final ClinicService clinicService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthFacade(DoctorService doctorService, ClinicService clinicService,
                      PasswordEncoder passwordEncoder, JwtService jwtService, AuditService auditService) {
        this.doctorService = doctorService;
        this.clinicService = clinicService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Doctor doctor = doctorService.findByDoctorCode(request.doctorCode())
                .filter(Doctor::isEnabled)
                .orElseThrow(() -> new UnauthorizedException("Invalid doctor code or secret"));
        if (!passwordEncoder.matches(request.secret(), doctor.getPasswordHash())) {
            auditService.log(doctor.getId(), "LOGIN_FAILED", "doctor", doctor.getId(), null);
            throw new UnauthorizedException("Invalid doctor code or secret");
        }
        auditService.log(doctor.getId(), "LOGIN", "doctor", doctor.getId(), null);
        String token = jwtService.issue(doctor.getId(), doctor.getDoctorCode());
        return new LoginResponse(token, jwtService.expirationMinutes(), toProfile(doctor));
    }

    @Transactional
    public DoctorProfile selectClinic(Doctor doctor, UUID clinicId) {
        Clinic clinic = clinicService.getById(clinicId);
        doctor.setClinic(clinic);
        doctorService.save(doctor);
        auditService.log(doctor.getId(), "SELECT_CLINIC", "doctor", doctor.getId(),
                Map.of("clinicId", clinicId.toString()));
        return toProfile(doctor);
    }

    public DoctorProfile toProfile(Doctor doctor) {
        Clinic clinic = doctor.getClinic();
        return new DoctorProfile(
                doctor.getId(),
                doctor.getFullName(),
                doctor.getDoctorCode(),
                clinic != null ? clinic.getId() : null,
                clinic != null ? clinic.getName() : null);
    }
}
