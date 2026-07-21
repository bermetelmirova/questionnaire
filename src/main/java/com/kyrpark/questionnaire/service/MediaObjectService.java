package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.MediaObject;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.MediaObjectRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Repository operations for {@link MediaObject} metadata (not the binaries). */
@Service
public class MediaObjectService {

    private final MediaObjectRepository repository;

    public MediaObjectService(MediaObjectRepository repository) {
        this.repository = repository;
    }

    public MediaObject save(MediaObject media) {
        return repository.save(media);
    }

    public MediaObject getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Media not found: " + id));
    }

    public Optional<MediaObject> findById(UUID id) {
        return repository.findById(id);
    }

    public Optional<MediaObject> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }
}
