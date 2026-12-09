package com.xmail.campaign_service.producer;

import com.xmail.campaign_service.dto.EmailRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailEventProducer {

    public static final String EMAIL_REQUESTED_TOPIC = "email.requested";

    private final KafkaTemplate<String, EmailRequestedEvent> kafkaTemplate;

    public void publish(EmailRequestedEvent event) {
        kafkaTemplate.send(EMAIL_REQUESTED_TOPIC, event.customerUuid().toString(), event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to publish event {} for campaign {}", event.eventId(), event.campaignUuid(), exception);
                    }
                });
    }
}