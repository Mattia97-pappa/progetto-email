package com.xmail.campaign_service.exception.custom;

import java.util.UUID;

public class CampaignNotFoundException extends RuntimeException{

public CampaignNotFoundException(UUID campaignUuid){
    super("campaign not found with uuid:"+campaignUuid);
}

}
