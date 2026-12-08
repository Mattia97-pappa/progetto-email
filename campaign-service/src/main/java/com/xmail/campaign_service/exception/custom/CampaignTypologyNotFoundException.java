package com.xmail.campaign_service.exception.custom;

public class CampaignTypologyNotFoundException extends RuntimeException{

public CampaignTypologyNotFoundException(String  typologyName){
    super("Campaign typology not found with name: "+typologyName);
}

}
