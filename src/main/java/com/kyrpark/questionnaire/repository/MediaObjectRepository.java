package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.MediaObject;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaObjectRepository extends JpaRepository<MediaObject, UUID> {

    Optional<MediaObject> findByObjectKey(String objectKey);

    Optional<MediaObject> findByClientUuid(UUID clientUuid);
}
