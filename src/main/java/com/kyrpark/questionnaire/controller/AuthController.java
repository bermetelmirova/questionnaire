package com.kyrpark.questionnaire.controller;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.dto.AuthDtos.DoctorProfile;
import com.kyrpark.questionnaire.dto.AuthDtos.LoginRequest;
import com.kyrpark.questionnaire.dto.AuthDtos.LoginResponse;
import com.kyrpark.questionnaire.dto.AuthDtos.SelectClinicRequest;
import com.kyrpark.questionnaire.exception.ApiExceptions.BadRequestException;
import com.kyrpark.questionnaire.facade.AuthFacade;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthFacade authService;

    public AuthController(AuthFacade authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public DoctorProfile me(@AuthenticationPrincipal Doctor doctor) {
        return authService.toProfile(doctor);
    }

    @PostMapping("/me/clinic")
    public DoctorProfile selectClinic(@AuthenticationPrincipal Doctor doctor,
                                      @Valid @RequestBody SelectClinicRequest request) {
        UUID clinicId;
        try {
            clinicId = UUID.fromString(request.clinicId());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("clinicId must be a valid UUID");
        }
        return authService.selectClinic(doctor, clinicId);
    }
}
