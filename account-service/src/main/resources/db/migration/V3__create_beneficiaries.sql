CREATE TABLE beneficiaries (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT      NOT NULL,
    nickname       VARCHAR(50) NOT NULL,
    account_number VARCHAR(12) NOT NULL,
    UNIQUE (user_id, account_number)
);