package com.xmail.campaign_service.dto;

import java.time.LocalDate;
import java.util.UUID;

public record CampaignResponseDto(
        UUID campaignUuid,
        String typologyName,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate
) {}
