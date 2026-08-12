package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.*;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "translations")
@EqualsAndHashCode(callSuper = true)
public class Translation extends BaseEntity {

    @Column(nullable = false, length = 40)
    private String type;

    @Column(nullable = false, length = 200)
    private String code;

    @Column(nullable = false, length = 2)
    private String lang;

    @Column(nullable = false, columnDefinition = "text")
    private String value;
}