package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/** Groups related patients for the FAMILY TREE / PEDIGREE form. */
@Getter
@Setter
@Entity
@Table(name = "family")
public class Family extends BaseEntity {

    /** Human-facing family identifier. */
    @Column(name = "fam_id", nullable = false, unique = true)
    private String famId;

    @Column(name = "client_uuid", unique = true)
    private UUID clientUuid;
}
