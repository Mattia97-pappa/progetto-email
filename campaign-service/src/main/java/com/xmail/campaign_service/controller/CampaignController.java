package com.xmail.campaign_service.controller;


import com.xmail.campaign_service.dto.CampaignRequest;
import com.xmail.campaign_service.dto.CampaignResponseDto;
import com.xmail.campaign_service.service.CampaignService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/campaign")
public class CampaignController {

    @Autowired
    CampaignService campaignService;


    @PostMapping("/create")
    public ResponseEntity<CampaignResponseDto> createCampaign(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CampaignRequest campaignRequest)  {

        return ResponseEntity.status(HttpStatus.CREATED).body(campaignService.createCampaign(campaignRequest, idempotencyKey));

    }

    @PostMapping("/{campaignUuid}/send")
    public ResponseEntity<Void> sendCampaign(@PathVariable UUID campaignUuid) {
        campaignService.sendCampaign(campaignUuid);
        return ResponseEntity.accepted().build();
    }

}
