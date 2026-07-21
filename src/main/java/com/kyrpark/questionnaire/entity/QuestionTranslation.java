package com.kyrpark.questionnaire.entity;

import com.kyrpark.questionnaire.enums.Lang;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "question_translation")
public class QuestionTranslation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private Lang lang;

    @Column(nullable = false, columnDefinition = "text")
    private String prompt;

    @Column(name = "help_text", columnDefinition = "text")
    private String helpText;

    /** Redundant ordering helper so translations sort deterministically. */
    @Column(name = "order_index", nullable = false)
    private int orderIndex = 0;
}
