-- V4__study_module.sql
-- Agrega las tablas del modulo de estudio:
-- subjects, questions, question_options, study_sessions, session_questions
-- y extiende flashcard_collections con subject_id y corte.

-- -------------------------------------------------------------------------
-- SUBJECTS (Materias)
-- -------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS subjects (
                                        id         BIGSERIAL    PRIMARY KEY,
                                        name       VARCHAR(200) NOT NULL UNIQUE,
    code       VARCHAR(50),
    created_at TIMESTAMP    NOT NULL,
    updated_at TIMESTAMP    NOT NULL
    );

-- -------------------------------------------------------------------------
-- Extender flashcard_collections con materia y corte
-- Se agregan como nullable para no romper colecciones existentes.
-- Deben poblarse antes de marcarlas NOT NULL en una migracion posterior.
-- -------------------------------------------------------------------------
ALTER TABLE flashcard_collections
    ADD COLUMN IF NOT EXISTS subject_id BIGINT REFERENCES subjects(id),
    ADD COLUMN IF NOT EXISTS corte      INTEGER;

CREATE INDEX IF NOT EXISTS idx_collections_subject_corte
    ON flashcard_collections(subject_id, corte);

-- -------------------------------------------------------------------------
-- QUESTIONS (Preguntas formales - herencia SINGLE_TABLE)
-- question_type: TRUE_FALSE | OPEN | CLOSED
-- -------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS questions (
                                         id             BIGSERIAL    PRIMARY KEY,
                                         question_type  VARCHAR(20)  NOT NULL,
    collection_id  BIGINT       NOT NULL REFERENCES flashcard_collections(id) ON DELETE CASCADE,
    question_text  TEXT         NOT NULL,
    correct_answer TEXT         NOT NULL,

    -- Solo TRUE_FALSE
    tf_correct_value BOOLEAN,

    -- Solo OPEN
    open_hint TEXT,

    created_at TIMESTAMP NOT NULL
    );

CREATE INDEX IF NOT EXISTS idx_questions_collection
    ON questions(collection_id);
CREATE INDEX IF NOT EXISTS idx_questions_type
    ON questions(question_type);
CREATE INDEX IF NOT EXISTS idx_questions_collection_type
    ON questions(collection_id, question_type);

-- -------------------------------------------------------------------------
-- QUESTION_OPTIONS (Opciones de preguntas cerradas)
-- -------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS question_options (
                                                question_id BIGINT       NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    option_text VARCHAR(500) NOT NULL
    );

CREATE INDEX IF NOT EXISTS idx_question_options_question
    ON question_options(question_id);

-- -------------------------------------------------------------------------
-- STUDY_SESSIONS
-- -------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS study_sessions (
                                              id             BIGSERIAL  PRIMARY KEY,
                                              user_id        BIGINT     NOT NULL REFERENCES app_users(id),
    subject_id     BIGINT     NOT NULL REFERENCES subjects(id),
    corte          INTEGER    NOT NULL,
    mode           VARCHAR(10) NOT NULL,
    status         VARCHAR(15) NOT NULL DEFAULT 'IN_PROGRESS',

    -- Solo PARCIAL
    exam_date    DATE,
    target_grade DOUBLE PRECISION,
    question_count INTEGER,

    -- Solo REPASO (null = TODAS)
    repaso_type VARCHAR(20),

    -- Score final (null mientras IN_PROGRESS)
    score DOUBLE PRECISION,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
    );

CREATE INDEX IF NOT EXISTS idx_study_sessions_user
    ON study_sessions(user_id);
CREATE INDEX IF NOT EXISTS idx_study_sessions_user_status
    ON study_sessions(user_id, status);
CREATE INDEX IF NOT EXISTS idx_study_sessions_user_completed
    ON study_sessions(user_id, updated_at DESC) WHERE status = 'COMPLETED';
CREATE INDEX IF NOT EXISTS idx_study_sessions_subject_corte
    ON study_sessions(subject_id, corte);

-- -------------------------------------------------------------------------
-- SESSION_QUESTIONS
-- Exactamente uno de question_id o flashcard_id debe ser no nulo.
-- -------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS session_questions (
                                                 id           BIGSERIAL PRIMARY KEY,
                                                 session_id   BIGINT    NOT NULL REFERENCES study_sessions(id) ON DELETE CASCADE,
    question_id  BIGINT    REFERENCES questions(id),
    flashcard_id BIGINT    REFERENCES flashcards(id),
    order_index  INTEGER   NOT NULL,
    user_answer  TEXT,
    is_correct   BOOLEAN,
    created_at   TIMESTAMP NOT NULL,
    updated_at   TIMESTAMP NOT NULL,

    CONSTRAINT chk_one_question_type CHECK (
(question_id  IS NOT NULL AND flashcard_id IS NULL) OR
(question_id  IS NULL     AND flashcard_id IS NOT NULL)
    )
    );

CREATE INDEX IF NOT EXISTS idx_session_questions_session
    ON session_questions(session_id);
CREATE INDEX IF NOT EXISTS idx_session_questions_session_order
    ON session_questions(session_id, order_index);