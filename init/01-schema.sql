-- Run by Postgres container on first start (docker-entrypoint-initdb.d)
CREATE TABLE IF NOT EXISTS orders (
    order_id   VARCHAR(36) PRIMARY KEY,
    amount     INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
