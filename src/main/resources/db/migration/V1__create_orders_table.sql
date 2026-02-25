CREATE TABLE orders (
    id          VARCHAR(36) PRIMARY KEY,
    amount      INTEGER NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL
);