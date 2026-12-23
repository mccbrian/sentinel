ALTER TABLE payments
    DROP CONSTRAINT chk_payments_status;

UPDATE payments
SET status = 'RISK_APPROVED',
    updated_at = CURRENT_TIMESTAMP
WHERE status = 'APPROVED';

UPDATE payments
SET status = 'RISK_BLOCKED',
    updated_at = CURRENT_TIMESTAMP
WHERE status = 'DECLINED';

ALTER TABLE payments
    ADD CONSTRAINT chk_payments_status
        CHECK (
            status IN (
                       'PENDING_RISK',
                       'RISK_APPROVED',
                       'UNDER_REVIEW',
                       'RISK_BLOCKED'
                )
            );