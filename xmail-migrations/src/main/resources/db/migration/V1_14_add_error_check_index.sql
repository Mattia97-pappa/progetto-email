ALTER TABLE email_sent
    ADD COLUMN error_message TEXT,
    ADD COLUMN last_insert TIMESTAMP,
    ADD COLUMN last_update TIMESTAMP,
    ADD CONSTRAINT chk_email_sent_state
        CHECK (email_state IN ('PENDING', 'SENT', 'FAILED', 'SKIPPED'));

CREATE INDEX idx_email_sent_customer_sent_date
    ON email_sent (customer_uuid, sent_date);

CREATE TRIGGER set_last_insert_and_last_update
    BEFORE INSERT
    ON email_sent
    FOR EACH ROW
    EXECUTE FUNCTION set_last_insert_and_last_update_fun();

CREATE TRIGGER update_last_update_date_after_update
    BEFORE UPDATE
    ON email_sent
    FOR EACH ROW
    EXECUTE FUNCTION set_last_update_date_update();