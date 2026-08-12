package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

import lombok.*;


@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "questionnaires")
@EqualsAndHashCode(callSuper = true)
public class Questionnaire extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int version = 1;

    @OneToMany(mappedBy = "questionnaire")
    @OrderBy("sortIndex ASC")
    private List<Stage> stages = new ArrayList<>();
}
