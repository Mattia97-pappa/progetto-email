package com.xmail.campaign_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CampaignRequest(
        @NotBlank(message = "typology is mandatory")
        String typologyName,

        @NotBlank(message = "title is mandatory")
        @Size(max=150)
        String title,


        String description,

        @NotNull
        LocalDate startDate,

        @NotNull
        LocalDate endDate
) {

}
