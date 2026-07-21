package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A single answer to a question within a form instance. Exactly one value shape
 * is populated depending on the question type.
 */
@Getter
@Setter
@Entity
@Table(name = "answer")
public class Answer extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_instance_id", nullable = false)
    private FormInstance formInstance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    /** Selected option ids for SINGLE_CHOICE / MULTI_CHOICE / YES_NO. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "option_ids", columnDefinition = "jsonb")
    private List<UUID> optionIds = new ArrayList<>();

    @Column(name = "text_value", columnDefinition = "text")
    private String textValue;

    @Column(name = "num_value", precision = 18, scale = 4)
    private BigDecimal numValue;

    @Column(name = "scale_value")
    private Integer scaleValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "media_id")
    private MediaObject media;

    @Column(name = "answered_at", nullable = false)
    private Instant answeredAt = Instant.now();

    @Column(name = "client_uuid", unique = true)
    private UUID clientUuid;
}
