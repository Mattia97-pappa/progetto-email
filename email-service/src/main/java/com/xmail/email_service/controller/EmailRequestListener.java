package com.xmail.email_service.controller;

import com.xmail.email_service.config.KafkaTopicConfig;
import com.xmail.email_service.event.EmailRequestEvent;
import com.xmail.email_service.service.EmailSenderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailRequestListener {

    private final EmailSenderService emailSenderService;

    @KafkaListener(topics = KafkaTopicConfig.EMAIL_REQUESTED_TOPIC)
    public void onEmailRequested(EmailRequestEvent event){
        log.info("received event {}", event.eventId());
        emailSenderService.send(event);
    }

}
