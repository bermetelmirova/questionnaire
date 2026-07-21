package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.dto.MediaDtos.ConfirmMediaRequest;
import com.kyrpark.questionnaire.dto.MediaDtos.MediaResponse;
import com.kyrpark.questionnaire.dto.MediaDtos.PresignRequest;
import com.kyrpark.questionnaire.dto.MediaDtos.PresignResponse;
import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.entity.MediaObject;
import com.kyrpark.questionnaire.enums.MediaKind;
import com.kyrpark.questionnaire.exception.ApiExceptions.BadRequestException;
import com.kyrpark.questionnaire.mapper.Mappers;
import com.kyrpark.questionnaire.service.AuditService;
import com.kyrpark.questionnaire.service.MediaObjectService;
import com.kyrpark.questionnaire.service.ObjectStorageService;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/** Media logic: presigned uploads to MinIO, confirmation, and direct uploads. */
@Component
public class MediaFacade {

    private final ObjectStorageService storage;
    private final MediaObjectService mediaService;
    private final AuditService auditService;

    public MediaFacade(ObjectStorageService storage, MediaObjectService mediaService, AuditService auditService) {
        this.storage = storage;
        this.mediaService = mediaService;
        this.auditService = auditService;
    }

    /** Issue a presigned PUT URL and register a pending (unconfirmed) media row. */
    @Transactional
    public PresignResponse presign(Doctor doctor, PresignRequest request) {
        storage.ensureBucket();
        String objectKey = buildObjectKey(request.kind(), request.filename());

        MediaObject media = new MediaObject();
        media.setBucket(storage.bucket());
        media.setObjectKey(objectKey);
        media.setKind(request.kind());
        media.setMime(request.mime());
        media.setUploadedBy(doctor);
        media.setConfirmed(false);
        media = mediaService.save(media);

        String uploadUrl = storage.presignPut(objectKey);
        Instant expiresAt = Instant.now().plus(storage.presignExpiryMinutes(), ChronoUnit.MINUTES);
        auditService.log(doctor.getId(), "PRESIGN_MEDIA", "media_object", media.getId(),
                Map.of("objectKey", objectKey));
        return new PresignResponse(media.getId(), storage.bucket(), objectKey, uploadUrl, expiresAt);
    }

    /** Confirm a presigned upload completed and record its metadata. */
    @Transactional
    public MediaResponse confirm(Doctor doctor, UUID mediaId, ConfirmMediaRequest request) {
        MediaObject media = mediaService.getById(mediaId);
        if (!media.getObjectKey().equals(request.objectKey())) {
            throw new BadRequestException("objectKey does not match media " + mediaId);
        }
        if (request.mime() != null) {
            media.setMime(request.mime());
        }
        media.setSizeBytes(request.sizeBytes());
        media.setSha256(request.sha256());
        media.setCapturedAt(request.capturedAt() != null ? request.capturedAt() : Instant.now());
        media.setUrl(storage.publicUrl(media.getObjectKey()));
        media.setConfirmed(true);
        mediaService.save(media);
        auditService.log(doctor.getId(), "CONFIRM_MEDIA", "media_object", media.getId(), null);
        return Mappers.media(media);
    }

    /** Direct multipart upload straight through the API to MinIO (small files). */
    @Transactional
    public MediaResponse upload(Doctor doctor, MultipartFile file, MediaKind kind, Instant capturedAt) {
        storage.ensureBucket();
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }
        String objectKey = buildObjectKey(kind, file.getOriginalFilename());
        try (InputStream in = file.getInputStream()) {
            storage.putObject(objectKey, in, file.getSize(), file.getContentType());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read upload stream", e);
        }
        String sha256;
        try {
            sha256 = sha256(file);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to hash upload", e);
        }

        MediaObject media = new MediaObject();
        media.setBucket(storage.bucket());
        media.setObjectKey(objectKey);
        media.setKind(kind);
        media.setMime(file.getContentType());
        media.setSizeBytes(file.getSize());
        media.setSha256(sha256);
        media.setCapturedAt(capturedAt != null ? capturedAt : Instant.now());
        media.setUrl(storage.publicUrl(objectKey));
        media.setUploadedBy(doctor);
        media.setConfirmed(true);
        media = mediaService.save(media);
        auditService.log(doctor.getId(), "UPLOAD_MEDIA", "media_object", media.getId(),
                Map.of("objectKey", objectKey));
        return Mappers.media(media);
    }

    @Transactional(readOnly = true)
    public MediaResponse get(UUID mediaId) {
        return Mappers.media(mediaService.getById(mediaId));
    }

    private String buildObjectKey(MediaKind kind, String filename) {
        String prefix = kind.name().toLowerCase();
        String safe = filename == null ? "file" : filename.replaceAll("[^A-Za-z0-9._-]", "_");
        return prefix + "/" + UUID.randomUUID() + "/" + safe;
    }

    private String sha256(MultipartFile file) throws IOException {
        try (InputStream in = file.getInputStream()) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
