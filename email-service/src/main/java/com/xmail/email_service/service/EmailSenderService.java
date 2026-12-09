package com.xmail.email_service.service;

import com.xmail.email_service.event.EmailRequestEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailSenderService {

private final JavaMailSender mailSender;
private final String from;

    public EmailSenderService(JavaMailSender mailSender, @Value("${xmail.mail.from}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    public void send(EmailRequestEvent event) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(event.email());
        message.setSubject(event.subject());
        message.setText(event.body());

        mailSender.send(message);

        log.info("Email sent to customer {} for campaign {}", event.customerUuid(), event.campaignUuid());
    }

}
