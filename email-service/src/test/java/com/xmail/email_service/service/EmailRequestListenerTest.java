package com.xmail.email_service.service;

import com.xmail.email_service.controller.EmailRequestListener;
import com.xmail.email_service.event.EmailRequestEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class EmailRequestListenerTest {

    @Mock
    private EmailSenderService emailSenderService;

    @InjectMocks
    private EmailRequestListener emailRequestListener;

    @Test
    void shouldDelegateEventToEmailSenderService() {
        EmailRequestEvent event = new EmailRequestEvent(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "mario.rossi@example.com", "Winter promo", "Discounts on electric cars");

        emailRequestListener.onEmailRequested(event);

        verify(emailSenderService).send(event);
    }


}
