-- ============================================================================
-- V1 : Core schema for the GP2 Kyrgyzstan Parkinson's field questionnaire backend
-- All timestamps are timestamptz (stored UTC). UUID primary keys are generated
-- by the application (Hibernate GenerationType.UUID).
-- ============================================================================

-- ---- Geography: District -> Region -> Village -> Street ---------------------
CREATE TABLE districts (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

CREATE TABLE regions (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    district_id UUID NOT NULL REFERENCES districts (id),
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_region_district ON regions (district_id);

CREATE TABLE villages (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    region_id   UUID NOT NULL REFERENCES regions (id),
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_village_region ON villages (region_id);

CREATE TABLE streets (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    village_id  UUID NOT NULL REFERENCES villages (id),
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_street_village ON streets (village_id);

-- ---- Clinics & doctors ------------------------------------------------------
CREATE TABLE clinics (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    code        TEXT NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

CREATE TABLE doctors (
    id            UUID PRIMARY KEY,
    full_name     TEXT NOT NULL,
    doctor_code   VARCHAR(6) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    clinic_id     UUID REFERENCES clinics (id),
    enabled       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL
);

-- ---- Questionnaire catalog ------------------------------------------------
CREATE TABLE questionnaires (
    id          UUID PRIMARY KEY,
    code        TEXT NOT NULL UNIQUE,
    name        TEXT NOT NULL,
    version     INTEGER NOT NULL DEFAULT 1,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

-- A stage is one page of a questionnaire: an ordered group of questions.
CREATE TABLE stages (
    id          UUID PRIMARY KEY,
    questionnaire_id  UUID NOT NULL REFERENCES questionnaires (id),
    code        TEXT NOT NULL,
    sort_index  INTEGER NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL,
    UNIQUE (questionnaire_id, code)
);
CREATE INDEX idx_stage_questionnaire ON stages (questionnaire_id);

CREATE TABLE questions (
    id          UUID PRIMARY KEY,
    stage_id    UUID NOT NULL REFERENCES stages (id),
    code        TEXT NOT NULL,
    sort_index  INTEGER NOT NULL,
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    type        VARCHAR(20) NOT NULL,
    validation  JSONB,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL,
    UNIQUE (stage_id, code)
);
CREATE INDEX idx_question_stage ON questions (stage_id);

CREATE TABLE question_options (
    id          UUID PRIMARY KEY,
    question_id UUID NOT NULL REFERENCES questions (id),
    order_index INTEGER NOT NULL,
    value       TEXT NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_option_question ON question_options (question_id);


CREATE TABLE translations (
    id         UUID PRIMARY KEY,
    type       VARCHAR(40) NOT NULL,
    code       VARCHAR(200) NOT NULL,
    lang       VARCHAR(2) NOT NULL,
    value      TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    UNIQUE (type, code, lang)
);
CREATE INDEX idx_translations_lookup ON translations (type, code);

-- ---- Families & patients ----------------------------------------------------
CREATE TABLE families (
    id          UUID PRIMARY KEY,
    fam_id      TEXT NOT NULL UNIQUE,
    client_uuid UUID UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

CREATE TABLE patients (
    id                   UUID PRIMARY KEY,
    anon_id              VARCHAR(8) NOT NULL UNIQUE,
    created_by_doctor_id UUID NOT NULL REFERENCES doctors (id),
    current_handler_id   UUID REFERENCES doctors (id),
    clinic_id            UUID NOT NULL REFERENCES clinics (id),
    family_id            UUID REFERENCES families (id),
    client_uuid          UUID UNIQUE,
    created_at           TIMESTAMPTZ NOT NULL,
    updated_at           TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_patient_clinic ON patients (clinic_id);
CREATE INDEX idx_patient_updated ON patients (updated_at);

-- ---- Media ------------------------------------------------------------------
CREATE TABLE medias (
    id          UUID PRIMARY KEY,
    bucket      TEXT NOT NULL,
    object_key  TEXT NOT NULL UNIQUE,
    url         TEXT,
    mime        TEXT,
    size_bytes  BIGINT,
    sha256      TEXT,
    kind        VARCHAR(10) NOT NULL,
    captured_at TIMESTAMPTZ,
    uploaded_by UUID REFERENCES doctors (id),
    linked_type TEXT,
    linked_id   UUID,
    confirmed   BOOLEAN NOT NULL DEFAULT FALSE,
    client_uuid UUID UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

-- ---- Form instances & answers ----------------------------------------------
CREATE TABLE form_instances (
    id           UUID PRIMARY KEY,
    patient_id   UUID NOT NULL REFERENCES patients (id),
    questionnaire_id UUID NOT NULL REFERENCES questionnaires (id),
    clinic_id    UUID NOT NULL REFERENCES clinics (id),
    status       VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    doctor_id    UUID NOT NULL REFERENCES doctors (id),
    completed_at TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL,
    updated_at   TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_form_patient ON form_instances (patient_id);
CREATE INDEX idx_form_updated ON form_instances (updated_at);

-- answers.patient_uuid is a bare (non-FK) unique UUID column as declared on the
-- Answer entity today; answer_type is stored as jsonb per the entity's column
-- definition, even though it holds a single AnswerType enum name.
CREATE TABLE answers (
    id               UUID PRIMARY KEY,
    form_instance_id UUID NOT NULL REFERENCES form_instances (id),
    patient_uuid     UUID UNIQUE,
    question_id      UUID NOT NULL REFERENCES questions (id),
    answer_type      JSONB,
    value            TEXT,
    option_ids       JSONB,
    media_id         UUID REFERENCES medias (id),
    answered_at      TIMESTAMPTZ NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_answer_form ON answers (form_instance_id);
-- one answer per (form_instance, question) so upserts are stable
CREATE UNIQUE INDEX uq_answer_form_question ON answers (form_instance_id, question_id);

-- ---- Separate patient uploads ----------------------------------------------
CREATE TABLE patient_upload (
    id          UUID PRIMARY KEY,
    patient_id  UUID NOT NULL REFERENCES patients (id),
    media_id    UUID NOT NULL REFERENCES medias (id),
    note        TEXT,
    uploaded_by UUID REFERENCES doctors (id),
    client_uuid UUID UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

-- ---- Append-only audit log --------------------------------------------------
CREATE TABLE audit_logs (
    id              UUID PRIMARY KEY,
    actor_doctor_id UUID,
    action          TEXT NOT NULL,
    entity_type     TEXT NOT NULL,
    entity_id       UUID,
    at              TIMESTAMPTZ NOT NULL,
    metadata_json   JSONB
);
CREATE INDEX idx_audit_entity ON audit_logs (entity_type, entity_id);
CREATE INDEX idx_audit_at ON audit_logs (at);

-- ---- Sync bookkeeping -------------------------------------------------------
CREATE TABLE sync_batch (
    id              UUID PRIMARY KEY,
    doctor_id       UUID NOT NULL REFERENCES doctors (id),
    received_at     TIMESTAMPTZ NOT NULL,
    item_count      INTEGER NOT NULL,
    accepted_count  INTEGER NOT NULL DEFAULT 0,
    conflict_count  INTEGER NOT NULL DEFAULT 0,
    error_count     INTEGER NOT NULL DEFAULT 0,
    status          VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL
);