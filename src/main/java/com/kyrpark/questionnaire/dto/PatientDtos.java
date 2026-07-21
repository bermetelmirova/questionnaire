package com.kyrpark.questionnaire.dto;

import java.time.Instant;
import java.util.UUID;

public final class PatientDtos {

    private PatientDtos() {
    }

    /** All fields optional: anon id and family are generated/linked server-side. */
    public record CreatePatientRequest(
            UUID clientUuid,
            String anonId,
            UUID familyId,
            String famId) {
    }

    public record PatientResponse(
            UUID id,
            String anonId,
            UUID clinicId,
            UUID createdByDoctorId,
            UUID currentHandlerId,
            UUID familyId,
            UUID clientUuid,
            Instant createdAt,
            Instant updatedAt) {
    }
}
