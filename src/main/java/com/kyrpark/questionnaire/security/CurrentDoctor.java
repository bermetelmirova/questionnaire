package com.kyrpark.questionnaire.security;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.exception.ApiExceptions.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Convenience accessor for the authenticated doctor. */
public final class CurrentDoctor {

    private CurrentDoctor() {
    }

    public static Doctor require() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Doctor doctor) {
            return doctor;
        }
        throw new UnauthorizedException("Not authenticated");
    }
}
