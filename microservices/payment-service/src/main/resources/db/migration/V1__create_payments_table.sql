CREATE TABLE payments (
    id         uuid PRIMARY KEY,
    user_id    uuid           NOT NULL,
    amount     NUMERIC(14, 2) NOT NULL,
    currency   VARCHAR(3)     NOT NULL,
    status     VARCHAR(32)    NOT NULL,
    created_at timestamptz    NOT NULL,
    updated_at timestamptz    NOT NULL,

    CONSTRAINT chk_payments_amount
        CHECK (amount > 0),

    CONSTRAINT chk_payments_currency
        CHECK (currency = 'USD'),

    CONSTRAINT chk_payments_status
        CHECK (status IN (
                          'PENDING_RISK',
                          'APPROVED',
                          'DECLINED'
            ))
);