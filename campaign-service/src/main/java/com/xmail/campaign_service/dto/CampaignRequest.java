package com.xmail.campaign_service.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

public record CampaignRequest(

        String typologyName,

        @NotBlank(message = "title is mandatory")
        @Size(max=150)
        String title,


        String description,

        @NotNull
        @FutureOrPresent
        LocalDate startDate,

        @Future
        @NotNull
        LocalDate endDate
){}