CREATE TABLE audit_records (
    transaction_id BIGINT PRIMARY KEY,
    details        VARCHAR(255) NOT NULL,
    recorded_at    TIMESTAMP(6) NOT NULL
);