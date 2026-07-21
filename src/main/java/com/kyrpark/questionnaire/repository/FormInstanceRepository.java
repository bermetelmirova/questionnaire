package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.FormInstance;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormInstanceRepository extends JpaRepository<FormInstance, UUID> {

    Optional<FormInstance> findByClientUuid(UUID clientUuid);

    List<FormInstance> findByPatientId(UUID patientId);

    List<FormInstance> findByUpdatedAtGreaterThanOrderByUpdatedAtAsc(Instant since);
}
