package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/**
 * An anonymous patient. No PII columns: demographics live as answers to the
 * PATIENT_FORM. Identified only by a generated anon_id (2 letters + 6 digits).
 */
@Getter
@Setter
@Entity
@Table(name = "patient")
public class Patient extends BaseEntity {

    @Column(name = "anon_id", length = 8, nullable = false, unique = true)
    private String anonId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_doctor_id", nullable = false)
    private Doctor createdByDoctor;

    /** Current handler; work can be picked up / reassigned between doctors. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_handler_id")
    private Doctor currentHandler;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinic clinic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "family_id")
    private Family family;

    @Column(name = "client_uuid", unique = true)
    private UUID clientUuid;
}
