CREATE TABLE wallet
(
    id               UUID PRIMARY KEY        DEFAULT gen_random_uuid(),
    user_id          UUID           NOT NULL,
    balance          NUMERIC(19, 4) NOT NULL DEFAULT 0,
    reserved_balance NUMERIC(19, 4) NOT NULL DEFAULT 0,
    currency         VARCHAR(3)     NOT NULL,
    status           VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    version          BIGINT         NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_wallet_user_currency
        UNIQUE (user_id, currency),

    CONSTRAINT chk_wallet_balance
        CHECK (balance >= 0),

    CONSTRAINT chk_reserved_balance
        CHECK (reserved_balance >= 0),

    CONSTRAINT chk_wallet_status
        CHECK (status IN ('ACTIVE', 'FROZEN', 'SUSPENDED', 'CLOSED'))
);


CREATE INDEX idx_wallet_customer
    ON wallet (user_id);

-- 2. Wallet transactions
CREATE TABLE wallet_transactions
(
    id                         UUID PRIMARY KEY        DEFAULT gen_random_uuid(),
    reference                  VARCHAR(100)   NOT NULL UNIQUE,
    type                       VARCHAR(20)    NOT NULL,
    amount                     NUMERIC(19, 4) NOT NULL,
    currency                   VARCHAR(3)     NOT NULL,
    source_wallet_id           UUID REFERENCES wallet (id),
    destination_wallet_id      UUID REFERENCES wallet (id),
    status                     VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    external_reference         VARCHAR(150),
    description                TEXT,
    reversal_of_transaction_id UUID
        REFERENCES wallet_transactions (id),
    created_at                 TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                 TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_transaction_amount CHECK (amount > 0),

    CONSTRAINT chk_transaction_type CHECK (
        type IN ('FUNDING', 'WITHDRAWAL', 'TRANSFER', 'REVERSAL', 'REFUND')
        ),

    CONSTRAINT chk_transaction_status CHECK (
        status IN ('PENDING', 'PROCESSING', 'SUCCESSFUL', 'FAILED', 'REVERSED')
        ),

    CONSTRAINT chk_different_wallets CHECK (
        source_wallet_id IS NULL
            OR destination_wallet_id IS NULL
            OR source_wallet_id <> destination_wallet_id
        )
);

CREATE TABLE wallet_ledger
(
    id             UUID PRIMARY KEY        DEFAULT gen_random_uuid(),
    transaction_id UUID           NOT NULL
        REFERENCES wallet_transactions (id),
    wallet_id      UUID           NOT NULL
        REFERENCES wallet (id),
    entry_type     VARCHAR(10)    NOT NULL,
    amount         NUMERIC(19, 4) NOT NULL,
    currency       VARCHAR(3)     NOT NULL,
    balance_after  NUMERIC(19, 4) NOT NULL,
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_ledger_entry_type
        CHECK (entry_type IN ('DEBIT', 'CREDIT')),

    CONSTRAINT chk_ledger_amount CHECK (amount > 0),

    CONSTRAINT uk_ledger_transaction_wallet_entry
        UNIQUE (transaction_id, wallet_id, entry_type)
);

CREATE TABLE outbox_events
(
    id             UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id   UUID         NOT NULL,
    event_type     VARCHAR(150) NOT NULL,
    payload        JSONB        NOT NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    retry_count    INTEGER      NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at   TIMESTAMPTZ,

    CONSTRAINT chk_outbox_status
        CHECK (status IN ('PENDING', 'PUBLISHED', 'FAILED')),

    CONSTRAINT chk_outbox_retry_count
        CHECK (retry_count >= 0)
);
