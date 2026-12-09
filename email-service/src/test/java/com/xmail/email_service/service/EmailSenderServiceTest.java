package com.xmail.email_service.service;

import com.xmail.email_service.event.EmailRequestEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class EmailSenderServiceTest {


    private static final String FROM = "noreply@xmail.local";

    @Mock
    private JavaMailSender mailSender;

    private EmailSenderService emailSenderService;

    @BeforeEach
    void setUp() {
        emailSenderService = new EmailSenderService(mailSender, FROM);
    }

    private EmailRequestEvent event() {
        return new EmailRequestEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "mario.rossi@example.com",
                "Winter promo",
                "Discounts on electric cars");
    }

    @Test
    void shouldSendEmailWithDataFromEvent() {
        EmailRequestEvent event = event();

        emailSenderService.send(event);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertEquals(FROM, message.getFrom());
        assertArrayEquals(new String[]{"mario.rossi@example.com"}, message.getTo());
        assertEquals("Winter promo", message.getSubject());
        assertEquals("Discounts on electric cars", message.getText());
    }

}
