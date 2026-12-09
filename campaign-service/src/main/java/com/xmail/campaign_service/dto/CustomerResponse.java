package com.xmail.campaign_service.dto;

import java.util.UUID;

public record CustomerResponse(
        UUID customerUuid,
        String customerName,
        String customerEmail
) {}
