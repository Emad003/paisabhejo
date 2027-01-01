CREATE TABLE accounts (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(12)   NOT NULL UNIQUE,
    user_id        BIGINT        NOT NULL,
    type           VARCHAR(20)   NOT NULL,
    balance        DECIMAL(19,2) NOT NULL DEFAULT 0,
    CONSTRAINT chk_balance CHECK (type = 'SYSTEM' OR balance >= 0)
);

CREATE TABLE ledger_transactions (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    idempotency_key VARCHAR(64)  NOT NULL UNIQUE,
    created_at      TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);

CREATE TABLE ledger_entries (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id BIGINT        NOT NULL,
    account_id     BIGINT        NOT NULL,
    amount         DECIMAL(19,2) NOT NULL,  -- positive = credit, negative = debit
    FOREIGN KEY (transaction_id) REFERENCES ledger_transactions(id),
    FOREIGN KEY (account_id) REFERENCES accounts(id)
);

-- the bank's own cash account, the other side of every deposit [i am Inserting this a Dummy Request]
INSERT INTO accounts (account_number, user_id, type) VALUES ('000000000000', 0, 'SYSTEM');