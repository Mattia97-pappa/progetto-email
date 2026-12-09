package com.xmail.campaign_service.service;


import com.xmail.campaign_service.client.CustomerClient;
import com.xmail.campaign_service.dto.CustomerResponse;
import com.xmail.campaign_service.dto.EmailRequestedEvent;
import com.xmail.campaign_service.entity.Campaign;
import com.xmail.campaign_service.entity.CampaignStateEnum;
import com.xmail.campaign_service.producer.EmailEventProducer;
import com.xmail.campaign_service.repository.CampaignRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CampaignServiceTest {

@InjectMocks
CampaignService campaignService;

    @Mock
    private CampaignRepository campaignRepository;

    @Mock
    private CustomerClient customerClient;

    @Mock
    private EmailEventProducer emailEventProducer;


@Test
void test_shouldThrowExceptionWhenCampaignIsNotActive(){
    UUID campaignUuid = UUID.randomUUID();

    Campaign campaign = Campaign.builder()
            .campaignUuid(campaignUuid)
            .active(false)
            .campaignStateEnum(CampaignStateEnum.DRAFT)
            .endDate(LocalDate.now().plusMonths(1))
            .build();

    when(campaignRepository.findByCampaignUuid(campaignUuid)).thenReturn(Optional.of(campaign));

    ResponseStatusException exception = assertThrows(ResponseStatusException.class,
            () -> campaignService.sendCampaign(campaignUuid));

    assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    verify(campaignRepository, never()).updateStatus(any(), any(), any());
    verifyNoInteractions(customerClient, emailEventProducer);

}

    @Test
    void test_shouldThrowExceptionWhenCampaignStateIsNotDraft(){
        UUID campaignUuid = UUID.randomUUID();

        Campaign campaign = Campaign.builder()
                .campaignUuid(campaignUuid)
                .active(true)
                .campaignStateEnum(CampaignStateEnum.SENT)
                .endDate(LocalDate.now().plusMonths(1))
                .build();

        when(campaignRepository.findByCampaignUuid(campaignUuid)).thenReturn(Optional.of(campaign));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> campaignService.sendCampaign(campaignUuid));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(campaignRepository, never()).updateStatus(any(), any(), any());
        verifyNoInteractions(customerClient, emailEventProducer);

    }


    @Test
    void test_shouldThrowExceptionWhenCampaignEndDateIsBeforeToday(){
        UUID campaignUuid = UUID.randomUUID();

        Campaign campaign = Campaign.builder()
                .campaignUuid(campaignUuid)
                .active(true)
                .campaignStateEnum(CampaignStateEnum.SENT)
                .endDate(LocalDate.now().minusDays(4))
                .build();

        when(campaignRepository.findByCampaignUuid(campaignUuid)).thenReturn(Optional.of(campaign));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> campaignService.sendCampaign(campaignUuid));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(campaignRepository, never()).updateStatus(any(), any(), any());
        verifyNoInteractions(customerClient, emailEventProducer);

    }
    @Test
    void shouldThrowConflictWhenCampaignIsAlreadyBeingSentByAnotherRequest() {

        UUID campaignUuid = UUID.randomUUID();
        Campaign campaign = Campaign.builder()
                .campaignUuid(campaignUuid)
                .active(true)
                .campaignStateEnum(CampaignStateEnum.DRAFT)
                .endDate(LocalDate.now().plusMonths(1))
                .build();

        when(campaignRepository.findByCampaignUuid(campaignUuid)).thenReturn(Optional.of(campaign));
        when(campaignRepository.updateStatus(campaignUuid, CampaignStateEnum.DRAFT, CampaignStateEnum.SENDING))
                .thenReturn(0);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> campaignService.sendCampaign(campaignUuid));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verifyNoInteractions(customerClient, emailEventProducer);

    }

    @Test
    void shouldPublishOneEventPerCustomerAndMarkCampaignAsSent() {
        UUID campaignUuid = UUID.randomUUID();
        Campaign campaign = Campaign.builder()
                .campaignUuid(campaignUuid)
                .name("Winter promo")
                .description("Discounts on electric cars")
                .active(true)
                .campaignStateEnum(CampaignStateEnum.DRAFT)
                .endDate(LocalDate.now().plusMonths(1))
                .build();

        CustomerResponse mario = new CustomerResponse(UUID.randomUUID(), "Mario", "mario@example.com");
        CustomerResponse anna = new CustomerResponse(UUID.randomUUID(), "Anna", "anna@example.com");

        when(campaignRepository.findByCampaignUuid(campaignUuid)).thenReturn(Optional.of(campaign));
        when(campaignRepository.updateStatus(campaignUuid, CampaignStateEnum.DRAFT, CampaignStateEnum.SENDING))
                .thenReturn(1);
        when(customerClient.getAllCustomers()).thenReturn(List.of(mario, anna));

        campaignService.sendCampaign(campaignUuid);

        ArgumentCaptor<EmailRequestedEvent> eventCaptor = ArgumentCaptor.forClass(EmailRequestedEvent.class);
        verify(emailEventProducer, times(2)).publish(eventCaptor.capture());

        List<EmailRequestedEvent> events = eventCaptor.getAllValues();
        EmailRequestedEvent first = events.get(0);
        assertEquals(campaignUuid, first.campaignUuid());
        assertEquals(mario.customerUuid(), first.customerUuid());
        assertEquals("mario@example.com", first.email());
        assertEquals("Winter promo", first.subject());
        assertEquals("Discounts on electric cars", first.body());
        assertNotNull(first.eventId());

        assertEquals(anna.customerUuid(), events.get(1).customerUuid());
        assertNotEquals(first.eventId(), events.get(1).eventId());

        assertEquals(CampaignStateEnum.SENT, campaign.getCampaignStateEnum());
        assertNotNull(campaign.getSentDate());
        verify(campaignRepository).save(campaign);
    }



}
