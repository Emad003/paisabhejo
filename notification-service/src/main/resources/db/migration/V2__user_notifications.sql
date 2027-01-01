CREATE TABLE user_notifications (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT       NOT NULL,
    transaction_id BIGINT       NOT NULL,
    message        VARCHAR(255) NOT NULL,
    UNIQUE (user_id, transaction_id)
);