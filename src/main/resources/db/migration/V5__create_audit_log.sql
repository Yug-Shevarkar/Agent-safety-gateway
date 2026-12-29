CREATE TABLE audit_log (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    actor       VARCHAR(50) NOT NULL,
    tool        VARCHAR(50) NOT NULL,
    input       TEXT NOT NULL,
    decision    VARCHAR(10) NOT NULL,
    approval_id BIGINT,
    result      VARCHAR(255) NOT NULL
);
