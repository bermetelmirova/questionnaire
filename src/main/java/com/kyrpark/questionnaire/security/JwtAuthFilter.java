package com.kyrpark.questionnaire.security;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.repository.DoctorRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Validates the Bearer token and loads the current {@link Doctor} as principal. */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final DoctorRepository doctorRepository;

    public JwtAuthFilter(JwtService jwtService, DoctorRepository doctorRepository) {
        this.jwtService = jwtService;
        this.doctorRepository = doctorRepository;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(7);
            try {
                UUID doctorId = jwtService.parseDoctorId(token);
                Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
                if (doctor != null && doctor.isEnabled()) {
                    var auth = new UsernamePasswordAuthenticationToken(
                            doctor, null, List.of(new SimpleGrantedAuthority("ROLE_DOCTOR")));
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception ignored) {
                // invalid/expired token -> stays unauthenticated
            }
        }
        chain.doFilter(request, response);
    }
}
