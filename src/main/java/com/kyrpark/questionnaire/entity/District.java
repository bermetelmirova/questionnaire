package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Top level of the geography tree: District -> Region -> Village -> Street. */
@Getter
@Setter
@Entity
@Table(name = "district")
public class District extends BaseEntity {

    @Column(nullable = false)
    private String name;
}
