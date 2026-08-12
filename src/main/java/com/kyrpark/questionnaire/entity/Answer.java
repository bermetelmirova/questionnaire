package com.kyrpark.questionnaire.entity;

import com.kyrpark.questionnaire.enums.AnswerType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;


@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "answers")
@EqualsAndHashCode(callSuper = true)
public class Answer extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_instance_id", nullable = false)
    private FormInstance formInstance;


    @Column(name = "patient_uuid", unique = true)
    private UUID patientId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Enumerated(EnumType.STRING)
    @Column(name = "answer_type", columnDefinition = "jsonb")
    private AnswerType answerType;

    @Column(name = "value", columnDefinition = "text")
    private String value;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "option_ids", columnDefinition = "jsonb")
    private List<UUID> optionIds = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "media_id")
    private Media media;

    @Column(name = "answered_at", nullable = false)
    private Instant answeredAt = Instant.now();
}
