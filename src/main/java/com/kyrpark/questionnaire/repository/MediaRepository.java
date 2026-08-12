package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Media;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaRepository extends JpaRepository<Media, UUID> {

    Optional<Media> findByObjectKey(String objectKey);

    Optional<Media> findByClientUuid(UUID clientUuid);
}
