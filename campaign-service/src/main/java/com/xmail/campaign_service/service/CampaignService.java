package com.xmail.campaign_service.service;

import com.xmail.campaign_service.dto.CampaignRequest;
import com.xmail.campaign_service.dto.CampaignResponseDto;
import com.xmail.campaign_service.repository.CampaignRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CampaignService {


    @Autowired
    CampaignRepository campaignRepository;


    public String createCampaign(CampaignRequest campaignRequest){


return "helloWord";
    }


}
