-- ============================================================================
-- V1 : Core schema for the GP2 Kyrgyzstan Parkinson's field questionnaire backend
-- All timestamps are timestamptz (stored UTC). UUID primary keys are generated
-- by the application (Hibernate GenerationType.UUID).
-- ============================================================================

-- ---- Geography: District -> Region -> Village -> Street ---------------------
CREATE TABLE district (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

CREATE TABLE region (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    district_id UUID NOT NULL REFERENCES district (id),
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_region_district ON region (district_id);

CREATE TABLE village (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    region_id   UUID NOT NULL REFERENCES region (id),
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_village_region ON village (region_id);

CREATE TABLE street (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    village_id  UUID NOT NULL REFERENCES village (id),
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_street_village ON street (village_id);

-- ---- Clinics & doctors ------------------------------------------------------
CREATE TABLE clinic (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    code        TEXT NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

CREATE TABLE doctor (
    id            UUID PRIMARY KEY,
    full_name     TEXT NOT NULL,
    doctor_code   VARCHAR(6) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    clinic_id     UUID REFERENCES clinic (id),
    enabled       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL
);

-- ---- Test catalog -----------------------------------------------------------
CREATE TABLE test_definition (
    id                  UUID PRIMARY KEY,
    code                TEXT NOT NULL UNIQUE,
    name                TEXT NOT NULL,
    version             INTEGER NOT NULL DEFAULT 1,
    is_interactive      BOOLEAN NOT NULL DEFAULT TRUE,
    supports_paper_mode BOOLEAN NOT NULL DEFAULT TRUE,
    repeatable          BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL
);

CREATE TABLE question (
    id                 UUID PRIMARY KEY,
    test_definition_id UUID NOT NULL REFERENCES test_definition (id),
    code               TEXT NOT NULL,
    order_index        INTEGER NOT NULL,
    type               VARCHAR(20) NOT NULL,
    accepts_media      BOOLEAN NOT NULL DEFAULT FALSE,
    required           BOOLEAN NOT NULL DEFAULT FALSE,
    validation_json    JSONB,
    created_at         TIMESTAMPTZ NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL,
    UNIQUE (test_definition_id, code)
);
CREATE INDEX idx_question_test ON question (test_definition_id);

CREATE TABLE question_translation (
    id          UUID PRIMARY KEY,
    question_id UUID NOT NULL REFERENCES question (id),
    lang        VARCHAR(2) NOT NULL,
    prompt      TEXT NOT NULL,
    help_text   TEXT,
    order_index INTEGER NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL,
    UNIQUE (question_id, lang)
);

CREATE TABLE question_option (
    id          UUID PRIMARY KEY,
    question_id UUID NOT NULL REFERENCES question (id),
    order_index INTEGER NOT NULL,
    value       TEXT NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_option_question ON question_option (question_id);

CREATE TABLE question_option_translation (
    id          UUID PRIMARY KEY,
    option_id   UUID NOT NULL REFERENCES question_option (id),
    lang        VARCHAR(2) NOT NULL,
    label       TEXT NOT NULL,
    order_index INTEGER NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL,
    UNIQUE (option_id, lang)
);

-- ---- Families & patients ----------------------------------------------------
CREATE TABLE family (
    id          UUID PRIMARY KEY,
    fam_id      TEXT NOT NULL UNIQUE,
    client_uuid UUID UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

CREATE TABLE patient (
    id                   UUID PRIMARY KEY,
    anon_id              VARCHAR(8) NOT NULL UNIQUE,
    created_by_doctor_id UUID NOT NULL REFERENCES doctor (id),
    current_handler_id   UUID REFERENCES doctor (id),
    clinic_id            UUID NOT NULL REFERENCES clinic (id),
    family_id            UUID REFERENCES family (id),
    client_uuid          UUID UNIQUE,
    created_at           TIMESTAMPTZ NOT NULL,
    updated_at           TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_patient_clinic ON patient (clinic_id);
CREATE INDEX idx_patient_updated ON patient (updated_at);

-- ---- Media ------------------------------------------------------------------
CREATE TABLE media_object (
    id          UUID PRIMARY KEY,
    bucket      TEXT NOT NULL,
    object_key  TEXT NOT NULL UNIQUE,
    url         TEXT,
    mime        TEXT,
    size_bytes  BIGINT,
    sha256      TEXT,
    kind        VARCHAR(10) NOT NULL,
    captured_at TIMESTAMPTZ,
    uploaded_by UUID REFERENCES doctor (id),
    linked_type TEXT,
    linked_id   UUID,
    confirmed   BOOLEAN NOT NULL DEFAULT FALSE,
    client_uuid UUID UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

-- ---- Form instances & answers ----------------------------------------------
CREATE TABLE form_instance (
    id                 UUID PRIMARY KEY,
    patient_id         UUID NOT NULL REFERENCES patient (id),
    test_definition_id UUID NOT NULL REFERENCES test_definition (id),
    clinic_id          UUID NOT NULL REFERENCES clinic (id),
    status             VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    mode               VARCHAR(20) NOT NULL DEFAULT 'INTERACTIVE',
    paper_score        NUMERIC(10,2),
    created_by         UUID NOT NULL REFERENCES doctor (id),
    current_handler_id UUID NOT NULL REFERENCES doctor (id),
    client_uuid        UUID UNIQUE,
    completed_at       TIMESTAMPTZ,
    created_at         TIMESTAMPTZ NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_form_patient ON form_instance (patient_id);
CREATE INDEX idx_form_updated ON form_instance (updated_at);

CREATE TABLE answer (
    id               UUID PRIMARY KEY,
    form_instance_id UUID NOT NULL REFERENCES form_instance (id),
    question_id      UUID NOT NULL REFERENCES question (id),
    option_ids       JSONB,
    text_value       TEXT,
    num_value        NUMERIC(18,4),
    scale_value      INTEGER,
    media_id         UUID REFERENCES media_object (id),
    answered_at      TIMESTAMPTZ NOT NULL,
    client_uuid      UUID UNIQUE,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_answer_form ON answer (form_instance_id);
-- one answer per (form_instance, question) so upserts are stable
CREATE UNIQUE INDEX uq_answer_form_question ON answer (form_instance_id, question_id);

-- ---- Form sessions (mic recording) -----------------------------------------
CREATE TABLE form_session (
    id               UUID PRIMARY KEY,
    form_instance_id UUID REFERENCES form_instance (id),
    patient_id       UUID NOT NULL REFERENCES patient (id),
    doctor_id        UUID NOT NULL REFERENCES doctor (id),
    started_at       TIMESTAMPTZ NOT NULL,
    ended_at         TIMESTAMPTZ,
    audio_media_id   UUID REFERENCES media_object (id),
    client_uuid      UUID UNIQUE,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL
);

-- ---- Separate patient uploads ----------------------------------------------
CREATE TABLE patient_upload (
    id          UUID PRIMARY KEY,
    patient_id  UUID NOT NULL REFERENCES patient (id),
    media_id    UUID NOT NULL REFERENCES media_object (id),
    note        TEXT,
    uploaded_by UUID REFERENCES doctor (id),
    client_uuid UUID UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);

-- ---- Append-only audit log --------------------------------------------------
CREATE TABLE audit_log (
    id              UUID PRIMARY KEY,
    actor_doctor_id UUID,
    action          TEXT NOT NULL,
    entity_type     TEXT NOT NULL,
    entity_id       UUID,
    at              TIMESTAMPTZ NOT NULL,
    metadata_json   JSONB
);
CREATE INDEX idx_audit_entity ON audit_log (entity_type, entity_id);
CREATE INDEX idx_audit_at ON audit_log (at);

-- ---- Sync bookkeeping -------------------------------------------------------
CREATE TABLE sync_batch (
    id              UUID PRIMARY KEY,
    doctor_id       UUID NOT NULL REFERENCES doctor (id),
    received_at     TIMESTAMPTZ NOT NULL,
    item_count      INTEGER NOT NULL,
    accepted_count  INTEGER NOT NULL DEFAULT 0,
    conflict_count  INTEGER NOT NULL DEFAULT 0,
    error_count     INTEGER NOT NULL DEFAULT 0,
    status          VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL
);
