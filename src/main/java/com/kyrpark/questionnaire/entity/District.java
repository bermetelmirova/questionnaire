package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "districts")
@EqualsAndHashCode(callSuper = true)
public class District extends BaseEntity {

    @Column(nullable = false)
    private String name;
}
