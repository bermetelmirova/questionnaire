package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** A doctor is the authenticated user of the system. */
@Getter
@Setter
@Entity
@Table(name = "doctor")
public class Doctor extends BaseEntity {

    @Column(name = "full_name", nullable = false)
    private String fullName;

    /** Unique 6-digit login code. */
    @Column(name = "doctor_code", length = 6, nullable = false, unique = true)
    private String doctorCode;

    /** BCrypt hash of the doctor's secret/PIN. */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /** Home clinic; the active clinic is selected per session and stamped on records. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clinic_id")
    private Clinic clinic;

    @Column(nullable = false)
    private boolean enabled = true;
}
