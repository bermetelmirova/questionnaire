package com.kyrpark.questionnaire.dto.sync;

import com.kyrpark.questionnaire.dto.FormDtos.FormInstanceResponse;
import com.kyrpark.questionnaire.dto.PatientDtos.PatientResponse;
import java.time.Instant;
import java.util.List;

/** Server-side changes since a given timestamp, for the client to pull. */
public record ChangesResponse(
        Instant serverTime,
        Instant since,
        List<PatientResponse> patients,
        List<FormInstanceResponse> formInstances) {
}
