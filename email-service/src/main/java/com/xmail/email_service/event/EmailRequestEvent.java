package com.xmail.email_service.event;

import java.util.UUID;

public record EmailRequestEvent(
        UUID eventId,
        UUID campaignUuid,
        UUID customerUuid,
        String email,
        String subject,
        String body
) {
}
