package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;

import lombok.*;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "families")
@EqualsAndHashCode(callSuper = true)
public class Family extends BaseEntity {
    @Column(name = "fam_id", nullable = false, unique = true)
    private String famId;

    @Column(name = "client_uuid", unique = true)
    private UUID clientUuid;
}
