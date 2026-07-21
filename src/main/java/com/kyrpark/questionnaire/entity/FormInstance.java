package com.kyrpark.questionnaire.entity;

import com.kyrpark.questionnaire.enums.FormMode;
import com.kyrpark.questionnaire.enums.FormStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/** One administration of a test to a patient. */
@Getter
@Setter
@Entity
@Table(name = "form_instance")
public class FormInstance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_definition_id", nullable = false)
    private TestDefinition testDefinition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinic clinic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormStatus status = FormStatus.IN_PROGRESS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormMode mode = FormMode.INTERACTIVE;

    /** Manually entered total when captured in PAPER mode. */
    @Column(name = "paper_score", precision = 10, scale = 2)
    private BigDecimal paperScore;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private Doctor createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_handler_id", nullable = false)
    private Doctor currentHandler;

    @Column(name = "client_uuid", unique = true)
    private UUID clientUuid;

    @Column(name = "completed_at")
    private Instant completedAt;
}
