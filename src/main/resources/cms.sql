
CREATE EXTENSION IF NOT EXISTS "pgcrypto";


CREATE SCHEMA IF NOT EXISTS cms;


CREATE TABLE IF NOT EXISTS cms.tbl_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    status VARCHAR(255) NOT NULL,
    balance NUMERIC(19,2) NOT NULL DEFAULT 0
);


CREATE TABLE IF NOT EXISTS cms.tbl_cards (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    status VARCHAR(255) NOT NULL,
    expiry_date TIMESTAMP NOT NULL DEFAULT now(),
    card_number VARCHAR(255) NOT NULL
);


CREATE TABLE IF NOT EXISTS cms.tbl_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_amount NUMERIC(19,2) NOT NULL,
    transaction_date TIMESTAMP NOT NULL,
    transaction_type VARCHAR(255) NOT NULL,
    account_id UUID NOT NULL,
    card_id UUID NOT NULL,
    response VARCHAR(20),
    CONSTRAINT fk_account
        FOREIGN KEY(account_id)
        REFERENCES cms.tbl_accounts(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_card
        FOREIGN KEY(card_id)
        REFERENCES cms.tbl_cards(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS cms.tbl_fraud_check (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    fraud_limit NUMERIC(15,2) NOT NULL DEFAULT 10000,
    time_interval BIGINT NOT NULL
);
