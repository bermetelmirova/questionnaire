package com.kyrpark.questionnaire.entity;

import com.kyrpark.questionnaire.enums.QuestionType;
import com.kyrpark.questionnaire.validation.Validation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "questions")
@EqualsAndHashCode(callSuper = true)
public class Question extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @Column(nullable = false)
    private String code;

    @Column(name = "sort_index", nullable = false)
    private int sortIndex;

    @Column(name = "is_required")
    private boolean isRequired;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuestionType type;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation", columnDefinition = "jsonb")
    private Validation validation;

    @OneToMany(mappedBy = "question")
    @OrderBy("orderIndex ASC")
    private List<QuestionOption> options = new ArrayList<>();
}
