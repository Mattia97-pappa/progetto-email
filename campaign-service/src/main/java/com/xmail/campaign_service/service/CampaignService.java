package com.xmail.campaign_service.service;

import com.xmail.campaign_service.dto.CampaignRequest;
import com.xmail.campaign_service.dto.CampaignResponseDto;
import com.xmail.campaign_service.entity.AdvertisingTypology;
import com.xmail.campaign_service.entity.Campaign;
import com.xmail.campaign_service.exception.custom.CampaignTypologyNotFoundException;
import com.xmail.campaign_service.exception.custom.DateOfStartException;
import com.xmail.campaign_service.repository.CampaignRepository;
import com.xmail.campaign_service.repository.TypologyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;


import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
public class CampaignService  {

    @Autowired
    CampaignRepository campaignRepository;

    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    TypologyRepository typologyRepository;


    @Autowired
    StringRedisTemplate stringRedisTemplate;

    private static final String IDEMPOTENCY_PREFIX = "idempotency:campaign:create:";
    private static final String PROCESSING = "PROCESSING";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    public CampaignResponseDto createCampaign(CampaignRequest campaignRequest, String idempotencyKey)  {

        String redisKey = IDEMPOTENCY_PREFIX + idempotencyKey;

        verifyCampaignRequest(campaignRequest);

        Boolean firstTime = stringRedisTemplate.opsForValue().setIfAbsent(redisKey, PROCESSING, IDEMPOTENCY_TTL);


        if(!Boolean.TRUE.equals((firstTime))){
            return getStoredResponse(redisKey);
        }

        try{
            Campaign campaign = Campaign.builder()
                    .campaignUuid(UUID.randomUUID())
                    .typology(getTypologyFromRequest(campaignRequest.typologyName()))
                    .name(campaignRequest.title())
                    .description(campaignRequest.description())
                    .startDate(campaignRequest.startDate()).endDate(campaignRequest.endDate()).active(true).build();

            campaignRepository.save(campaign);

            CampaignResponseDto response = new CampaignResponseDto(
                    campaign.getCampaignUuid(), campaignRequest.typologyName(), campaign.getName(),
                    campaign.getDescription(), campaign.getStartDate(), campaign.getEndDate());

            stringRedisTemplate.opsForValue()
                    .set(redisKey, jsonMapper.writeValueAsString(response), IDEMPOTENCY_TTL);

            log.info("Campaign created: {}", campaign.getCampaignUuid());

            return response;

        }catch (RuntimeException exception){
            stringRedisTemplate.delete(redisKey);
            throw  exception;
        }
    }

    private CampaignResponseDto getStoredResponse(String redisKey){

        String stored = stringRedisTemplate.opsForValue().get(redisKey);

        if(stored ==null || PROCESSING.equals(stored)){
            log.warn("Campaign creation already in progress for key {}", redisKey);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "campaign creation already in progress");
        }
        log.info("Duplicate request, returning stored response for key {}", redisKey);
        return jsonMapper.readValue(stored, CampaignResponseDto.class);
    }


    private AdvertisingTypology getTypologyFromRequest(String campaignRequestTypologyName) {

        return typologyRepository.findByTypologyName(campaignRequestTypologyName)
                .orElseThrow(() -> new CampaignTypologyNotFoundException(campaignRequestTypologyName));
    }

    private void verifyCampaignRequest(CampaignRequest campaignRequest){

        if(campaignRequest.startDate().isAfter( campaignRequest.endDate())){
            throw new DateOfStartException();
        }

    }

}
