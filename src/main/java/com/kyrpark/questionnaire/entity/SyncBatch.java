package com.kyrpark.questionnaire.entity;

import com.kyrpark.questionnaire.enums.SyncStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

/** Bookkeeping for one air-sync push. */
@Getter
@Setter
@Entity
@Table(name = "sync_batch")
public class SyncBatch extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt = Instant.now();

    @Column(name = "item_count", nullable = false)
    private int itemCount;

    @Column(name = "accepted_count", nullable = false)
    private int acceptedCount;

    @Column(name = "conflict_count", nullable = false)
    private int conflictCount;

    @Column(name = "error_count", nullable = false)
    private int errorCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SyncStatus status = SyncStatus.RECEIVED;
}
