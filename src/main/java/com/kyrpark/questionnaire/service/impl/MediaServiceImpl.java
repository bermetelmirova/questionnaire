package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.Media;
import com.kyrpark.questionnaire.exception.ApiExceptions.NotFoundException;
import com.kyrpark.questionnaire.repository.MediaRepository;
import java.util.Optional;
import java.util.UUID;

import com.kyrpark.questionnaire.service.MediaService;
import org.springframework.stereotype.Service;

@Service
public class MediaServiceImpl implements MediaService {

    private final MediaRepository repository;

    public MediaServiceImpl(MediaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Media save(Media media) {
        return repository.save(media);
    }

    @Override
    public Media getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Media not found: " + id));
    }

    @Override
    public Optional<Media> findById(UUID id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Media> findByClientUuid(UUID clientUuid) {
        return repository.findByClientUuid(clientUuid);
    }
}