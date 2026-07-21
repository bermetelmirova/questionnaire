package com.kyrpark.questionnaire.entity;

import com.kyrpark.questionnaire.enums.MediaKind;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/**
 * Metadata for a binary stored in MinIO. Only the object key/url + metadata live
 * in Postgres; the binary itself is uploaded directly to MinIO (presigned PUT).
 */
@Getter
@Setter
@Entity
@Table(name = "media_object")
public class MediaObject extends BaseEntity {

    @Column(nullable = false)
    private String bucket;

    @Column(name = "object_key", nullable = false, unique = true)
    private String objectKey;

    @Column(columnDefinition = "text")
    private String url;

    private String mime;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    private String sha256;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MediaKind kind;

    @Column(name = "captured_at")
    private Instant capturedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private Doctor uploadedBy;

    /** Polymorphic link back to the owning record (answer / form_instance / ...). */
    @Column(name = "linked_type")
    private String linkedType;

    @Column(name = "linked_id")
    private UUID linkedId;

    /** True once the client has confirmed the upload completed in MinIO. */
    @Column(nullable = false)
    private boolean confirmed = false;

    @Column(name = "client_uuid", unique = true)
    private UUID clientUuid;
}
