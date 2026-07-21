package com.kyrpark.questionnaire.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank String doctorCode,
            @NotBlank String secret) {
    }

    public record LoginResponse(String token, long expiresInMinutes, DoctorProfile doctor) {
    }

    public record SelectClinicRequest(@NotBlank String clinicId) {
    }

    public record DoctorProfile(
            UUID id,
            String fullName,
            String doctorCode,
            UUID clinicId,
            String clinicName) {
    }
}
