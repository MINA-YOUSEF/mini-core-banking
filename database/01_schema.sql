-- WARNING: drops and recreates the three tables. All data in them is lost.
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS customers;
DROP SEQUENCE IF EXISTS account_number_seq;

CREATE TABLE customers (
    customer_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL CHECK (length(trim(full_name)) > 0),
    email       VARCHAR(150) NOT NULL UNIQUE,
    national_id VARCHAR(20)  NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE SEQUENCE account_number_seq;

CREATE TABLE accounts (
    account_id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id    BIGINT        NOT NULL REFERENCES customers (customer_id),
    account_number VARCHAR(20)   NOT NULL UNIQUE
                   DEFAULT ('MB' || lpad(nextval('account_number_seq')::text, 10, '0')),
    balance        NUMERIC(19,2) NOT NULL DEFAULT 0 CHECK (balance >= 0),
    status         VARCHAR(10)   NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE transactions (
    transaction_id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_account_id  BIGINT REFERENCES accounts (account_id),
    to_account_id    BIGINT REFERENCES accounts (account_id),
    amount           NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    transaction_type VARCHAR(10)   NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    description      VARCHAR(255),
    CONSTRAINT chk_type_accounts CHECK (
        (transaction_type = 'DEPOSIT'    AND from_account_id IS NULL     AND to_account_id IS NOT NULL) OR
        (transaction_type = 'WITHDRAWAL' AND from_account_id IS NOT NULL AND to_account_id IS NULL) OR
        (transaction_type = 'TRANSFER'   AND from_account_id IS NOT NULL AND to_account_id IS NOT NULL
                                         AND from_account_id <> to_account_id)
    )
);

CREATE INDEX idx_accounts_customer ON accounts (customer_id);
CREATE INDEX idx_tx_from_date ON transactions (from_account_id, created_at);
CREATE INDEX idx_tx_to_date   ON transactions (to_account_id, created_at);
