package com.kyrpark.questionnaire.entity;

import com.kyrpark.questionnaire.enums.QuestionType;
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
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity
@Table(name = "question")
public class Question extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_definition_id", nullable = false)
    private TestDefinition testDefinition;

    /** Stable per-test question code (e.g. UPDRS_1_1) for scoring/mapping. */
    @Column(nullable = false)
    private String code;

    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuestionType type;

    @Column(name = "accepts_media", nullable = false)
    private boolean acceptsMedia = false;

    @Column(nullable = false)
    private boolean required = false;

    /** Free-form validation rules: {"min":1,"max":99,"integer":true,...}. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation_json", columnDefinition = "jsonb")
    private Map<String, Object> validation;

    @OneToMany(mappedBy = "question")
    @OrderBy("orderIndex ASC")
    private List<QuestionTranslation> translations = new ArrayList<>();

    @OneToMany(mappedBy = "question")
    @OrderBy("orderIndex ASC")
    private List<QuestionOption> options = new ArrayList<>();
}
