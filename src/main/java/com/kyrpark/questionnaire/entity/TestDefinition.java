package com.kyrpark.questionnaire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * A versioned, schema-driven definition of a form/test (UPDRS, NMSQ, MoCA, ...).
 * The client fetches these to render forms; the backend is the source of truth.
 */
@Getter
@Setter
@Entity
@Table(name = "test_definition")
public class TestDefinition extends BaseEntity {

    /** Stable machine code, e.g. UPDRS, NMSQ, MOCA, PATIENT_FORM. */
    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int version = 1;

    /** Whether the form can be scored item-by-item. */
    @Column(name = "is_interactive", nullable = false)
    private boolean interactive = true;

    /** Whether the form supports the "paper photo + manual score" capture mode. */
    @Column(name = "supports_paper_mode", nullable = false)
    private boolean supportsPaperMode = true;

    /** Whether the form is repeatable per patient (e.g. follow-up visits). */
    @Column(nullable = false)
    private boolean repeatable = false;

    @OneToMany(mappedBy = "testDefinition")
    @OrderBy("orderIndex ASC")
    private List<Question> questions = new ArrayList<>();
}
