ALTER TABLE advertising_campaign
    ADD COLUMN advertising_campaign_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    ADD COLUMN advertising_campaign_sent_at TIMESTAMP,
    ADD CONSTRAINT chk_advertising_campaign_status
        CHECK (advertising_campaign_status IN ('DRAFT', 'SENDING', 'SENT')),
    ADD CONSTRAINT uq_advertising_campaign_uuid UNIQUE (advertising_uuid);