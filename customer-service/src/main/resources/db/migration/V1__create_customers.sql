CREATE TABLE customers (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT       NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(10)  NOT NULL UNIQUE,
    date_of_birth DATE         NOT NULL,
    kyc_status    VARCHAR(20)  NOT NULL
);

