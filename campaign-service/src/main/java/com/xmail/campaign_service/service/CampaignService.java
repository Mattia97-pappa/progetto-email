package com.xmail.campaign_service.service;

import com.xmail.campaign_service.client.CustomerClient;
import com.xmail.campaign_service.dto.CampaignRequest;
import com.xmail.campaign_service.dto.CampaignResponseDto;
import com.xmail.campaign_service.dto.CustomerResponse;
import com.xmail.campaign_service.dto.EmailRequestedEvent;
import com.xmail.campaign_service.entity.AdvertisingTypology;
import com.xmail.campaign_service.entity.Campaign;
import com.xmail.campaign_service.entity.CampaignStateEnum;
import com.xmail.campaign_service.exception.custom.CampaignNotFoundException;
import com.xmail.campaign_service.exception.custom.CampaignTypologyNotFoundException;
import com.xmail.campaign_service.exception.custom.DateOfStartException;
import com.xmail.campaign_service.producer.EmailEventProducer;
import com.xmail.campaign_service.repository.CampaignRepository;
import com.xmail.campaign_service.repository.TypologyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;


import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class CampaignService {

    @Autowired
    CampaignRepository campaignRepository;

    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    TypologyRepository typologyRepository;

    @Autowired
    CustomerClient customerClient;

    @Autowired
    EmailEventProducer emailEventProducer;


    @Autowired
    StringRedisTemplate stringRedisTemplate;

    private static final String IDEMPOTENCY_PREFIX = "idempotency:campaign:create:";
    private static final String PROCESSING = "PROCESSING";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    public CampaignResponseDto createCampaign(CampaignRequest campaignRequest, String idempotencyKey) {

        String redisKey = IDEMPOTENCY_PREFIX + idempotencyKey;

        verifyCampaignRequest(campaignRequest);

        Boolean firstTime = stringRedisTemplate.opsForValue().setIfAbsent(redisKey, PROCESSING, IDEMPOTENCY_TTL);


        if (!Boolean.TRUE.equals((firstTime))) {
            return getStoredResponse(redisKey);
        }

        try {
            Campaign campaign = Campaign.builder()
                    .campaignUuid(UUID.randomUUID())
                    .typology(getTypologyFromRequest(campaignRequest.typologyName()))
                    .name(campaignRequest.title())
                    .description(campaignRequest.description())
                    .startDate(campaignRequest.startDate()).endDate(campaignRequest.endDate()).active(true)
                    .campaignStateEnum(CampaignStateEnum.DRAFT).build();

            campaignRepository.save(campaign);

            CampaignResponseDto response = new CampaignResponseDto(
                    campaign.getCampaignUuid(), campaignRequest.typologyName(), campaign.getName(),
                    campaign.getDescription(), campaign.getStartDate(), campaign.getEndDate());

            stringRedisTemplate.opsForValue()
                    .set(redisKey, jsonMapper.writeValueAsString(response), IDEMPOTENCY_TTL);

            log.info("Campaign created: {}", campaign.getCampaignUuid());

            return response;

        } catch (RuntimeException exception) {
            stringRedisTemplate.delete(redisKey);
            throw exception;
        }
    }

    private CampaignResponseDto getStoredResponse(String redisKey) {

        String stored = stringRedisTemplate.opsForValue().get(redisKey);

        if (stored == null || PROCESSING.equals(stored)) {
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

    private void verifyCampaignRequest(CampaignRequest campaignRequest) {

        if (campaignRequest.startDate().isAfter(campaignRequest.endDate())) {
            throw new DateOfStartException();
        }

    }

    @Transactional
    public void sendCampaign(UUID campaignUuid) {


        Campaign campaign = campaignRepository.findByCampaignUuid(campaignUuid).orElseThrow(() ->
                new CampaignNotFoundException(campaignUuid));

        verifyCampaignToSend(campaign);

        int update = campaignRepository.updateStatus(campaignUuid, CampaignStateEnum.DRAFT, CampaignStateEnum.SENDING);

        if(update ==0){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "campaign has already been sent or is being sent");
        }

        List<CustomerResponse> customerResponse = customerClient.getAllCustomers();

        for (CustomerResponse customer : customerResponse) {
            EmailRequestedEvent event = new EmailRequestedEvent(
                    UUID.randomUUID(),
                    campaign.getCampaignUuid(),
                    customer.customerUuid(),
                    customer.customerEmail(),
                    campaign.getName(),
                    campaign.getDescription());

            emailEventProducer.publish(event);
        }

        campaign.setCampaignStateEnum(CampaignStateEnum.SENT);
        campaign.setSentDate(LocalDateTime.now());
        campaignRepository.save(campaign);
        log.info("Campaign {} queued for {} customers", campaignUuid, customerResponse.size());
    }


    private void verifyCampaignToSend(Campaign campaign) {

        if (!campaign.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "campaign is not active, you can't send it");
        }


        if (!CampaignStateEnum.DRAFT.equals(campaign.getCampaignStateEnum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "status is not draft and you can't send it");
        }


        if (campaign.getEndDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "end of campaign is before the current day");
        }

    }

}
