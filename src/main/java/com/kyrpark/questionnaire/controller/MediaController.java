package com.kyrpark.questionnaire.controller;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.enums.MediaKind;
import com.kyrpark.questionnaire.dto.MediaDtos.ConfirmMediaRequest;
import com.kyrpark.questionnaire.dto.MediaDtos.MediaResponse;
import com.kyrpark.questionnaire.dto.MediaDtos.PresignRequest;
import com.kyrpark.questionnaire.dto.MediaDtos.PresignResponse;
import com.kyrpark.questionnaire.facade.MediaFacade;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/media")
public class MediaController {

    private final MediaFacade mediaService;

    public MediaController(MediaFacade mediaService) {
        this.mediaService = mediaService;
    }

    /** Preferred path for large audio/video: get a presigned PUT URL for MinIO. */
    @PostMapping("/presign")
    public PresignResponse presign(@AuthenticationPrincipal Doctor doctor,
                                   @Valid @RequestBody PresignRequest request) {
        return mediaService.presign(doctor, request);
    }

    /** Register metadata after a presigned upload finished. */
    @PostMapping("/{id}/confirm")
    public MediaResponse confirm(@AuthenticationPrincipal Doctor doctor,
                                 @PathVariable UUID id,
                                 @Valid @RequestBody ConfirmMediaRequest request) {
        return mediaService.confirm(doctor, id, request);
    }

    /** Direct multipart upload through the API (small files). */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MediaResponse upload(@AuthenticationPrincipal Doctor doctor,
                                @RequestParam("file") MultipartFile file,
                                @RequestParam("kind") MediaKind kind,
                                @RequestParam(value = "capturedAt", required = false) Instant capturedAt) {
        return mediaService.upload(doctor, file, kind, capturedAt);
    }

    @GetMapping("/{id}")
    public MediaResponse get(@PathVariable UUID id) {
        return mediaService.get(id);
    }
}
