package com.xmail.campaign_service.dto;

import java.util.UUID;

public record EmailRequestedEvent(
        UUID eventId,
        UUID campaignUuid,
        UUID customerUuid,
        String email,
        String subject,
        String body
) {}
