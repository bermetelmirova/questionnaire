package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.Media;
import java.util.Optional;
import java.util.UUID;

public interface MediaService {

    Media save(Media media);

    Media getById(UUID id);

    Optional<Media> findById(UUID id);

    Optional<Media> findByClientUuid(UUID clientUuid);
}