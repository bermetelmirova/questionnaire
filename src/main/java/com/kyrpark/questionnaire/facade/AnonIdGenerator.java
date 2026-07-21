package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.exception.ApiExceptions.ConflictException;
import com.kyrpark.questionnaire.service.PatientService;
import java.security.SecureRandom;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Generates and validates anonymous patient IDs: 2 uppercase letters + 6 digits
 * (e.g. {@code AB123456}).
 */
@Component
public class AnonIdGenerator {

    public static final Pattern PATTERN = Pattern.compile("^[A-Z]{2}[0-9]{6}$");

    private static final char[] LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private static final int MAX_ATTEMPTS = 100;

    private final PatientService patientService;
    private final SecureRandom random = new SecureRandom();

    public AnonIdGenerator(PatientService patientService) {
        this.patientService = patientService;
    }

    /** Produce a well-formed anon id string (no uniqueness check). */
    public String generate() {
        StringBuilder sb = new StringBuilder(8);
        sb.append(LETTERS[random.nextInt(LETTERS.length)]);
        sb.append(LETTERS[random.nextInt(LETTERS.length)]);
        for (int i = 0; i < 6; i++) {
            sb.append((char) ('0' + random.nextInt(10)));
        }
        return sb.toString();
    }

    public static boolean isValid(String anonId) {
        return anonId != null && PATTERN.matcher(anonId).matches();
    }

    /** Generate an id not already present in the database. */
    public String generateUnique() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            String candidate = generate();
            if (!patientService.existsByAnonId(candidate)) {
                return candidate;
            }
        }
        throw new ConflictException("Could not generate a unique anon id after " + MAX_ATTEMPTS + " attempts");
    }
}
