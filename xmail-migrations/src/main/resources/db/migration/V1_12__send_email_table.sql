CREATE TABLE email_sent (

                              email_sent_id SERIAL primary key,
                              campaign_uuid UUID NOT NULL,
                              customer_uuid UUID NOT NULL,
                              email_state VARCHAR(25) NOT NULL,
                              sent_date TIMESTAMP,

    CONSTRAINT uq_email_sent_campaign_customer UNIQUE (campaign_uuid, customer_uuid)

);