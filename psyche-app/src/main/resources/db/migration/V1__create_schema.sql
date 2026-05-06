-- V1: Create schema for neuro-profiler
-- All tables follow BaseModel: id VARCHAR(36) PK, v BIGINT (optimistic lock), d BOOLEAN (soft delete)

CREATE TABLE IF NOT EXISTS assessment (
    id               VARCHAR(36)   NOT NULL,
    v                BIGINT        NOT NULL DEFAULT 0,
    d                BOOLEAN       NOT NULL DEFAULT FALSE,
    name             VARCHAR(255)  NOT NULL,
    description      VARCHAR(2048),
    type             VARCHAR(50),
    time_limit_seconds INTEGER,
    passing_score    INTEGER,
    max_score        INTEGER,
    is_active        BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_assessment PRIMARY KEY (id),
    CONSTRAINT uq_assessment_type UNIQUE (type)
);

CREATE TABLE IF NOT EXISTS question (
    id             VARCHAR(36)   NOT NULL,
    v              BIGINT        NOT NULL DEFAULT 0,
    d              BOOLEAN       NOT NULL DEFAULT FALSE,
    assessment_id  VARCHAR(36)   NOT NULL,
    text           VARCHAR(2048) NOT NULL,
    order_index    INTEGER       NOT NULL,
    type           VARCHAR(20)   NOT NULL DEFAULT 'LIKERT_SCALE',
    points         INTEGER                DEFAULT 1,
    required       BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_question PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS answer_option (
    id           VARCHAR(36)  NOT NULL,
    v            BIGINT       NOT NULL DEFAULT 0,
    d            BOOLEAN      NOT NULL DEFAULT FALSE,
    question_id  VARCHAR(36)  NOT NULL,
    text         VARCHAR(512) NOT NULL,
    order_index  INTEGER      NOT NULL,
    score_weight INTEGER               DEFAULT 0,
    is_correct   BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_answer_option PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS assessment_result (
    id                 VARCHAR(36)   NOT NULL,
    v                  BIGINT        NOT NULL DEFAULT 0,
    d                  BOOLEAN       NOT NULL DEFAULT FALSE,
    assessment_id      VARCHAR(36)   NOT NULL,
    participant_name   VARCHAR(255),
    participant_email  VARCHAR(255),
    start_time         TIMESTAMPTZ   NOT NULL,
    end_time           TIMESTAMPTZ,
    total_score        INTEGER,
    max_possible_score INTEGER,
    interpretation     VARCHAR(2048),
    status             VARCHAR(20)   NOT NULL DEFAULT 'IN_PROGRESS',
    notes              VARCHAR(2048),
    CONSTRAINT pk_assessment_result PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS response (
    id                 VARCHAR(36)   NOT NULL,
    v                  BIGINT        NOT NULL DEFAULT 0,
    d                  BOOLEAN       NOT NULL DEFAULT FALSE,
    result_id          VARCHAR(36)   NOT NULL,
    question_id        VARCHAR(36)   NOT NULL,
    selected_option_id VARCHAR(36),
    text_answer        VARCHAR(4096),
    score              INTEGER                DEFAULT 0,
    CONSTRAINT pk_response PRIMARY KEY (id)
);

-- Indexes on foreign keys and frequently filtered columns
CREATE INDEX IF NOT EXISTS idx_question_assessment_id        ON question        (assessment_id);
CREATE INDEX IF NOT EXISTS idx_answer_option_question_id     ON answer_option   (question_id);
CREATE INDEX IF NOT EXISTS idx_response_result_id            ON response        (result_id);
CREATE INDEX IF NOT EXISTS idx_response_question_id          ON response        (question_id);
CREATE INDEX IF NOT EXISTS idx_assessment_result_assessment  ON assessment_result (assessment_id);
CREATE INDEX IF NOT EXISTS idx_assessment_result_email       ON assessment_result (participant_email);
CREATE INDEX IF NOT EXISTS idx_assessment_result_status      ON assessment_result (status);
CREATE INDEX IF NOT EXISTS idx_assessment_active             ON assessment      (is_active);
