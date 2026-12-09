package com.xmail.campaign_service.controller;

import com.xmail.campaign_service.TestcontainersConfiguration;
import com.xmail.campaign_service.dto.CampaignRequest;
import com.xmail.campaign_service.dto.CampaignResponseDto;
import com.xmail.campaign_service.exception.custom.CampaignTypologyNotFoundException;
import com.xmail.campaign_service.exception.custom.DateOfStartException;
import com.xmail.campaign_service.service.CampaignService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;
import java.time.LocalDate;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CampaignController.class)
public class CampaignControllerTest {

    private static final String URL = "/campaign/create";
    private static final String IDEMPOTENCY_KEY = "8d3f2c71-5b9e-4a6d-b0e4-2f7a91c6e358";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private CampaignService campaignService;



    private CampaignRequest validRequest() {
        return new CampaignRequest(
                "ELECTRICS-CAR",
                "Winter electric car promo",
                "Discounts on electric cars for the winter season",
                LocalDate.now().plusDays(7),
                LocalDate.now().plusMonths(3));
    }

    private String toJson(CampaignRequest request) {
        return jsonMapper.writeValueAsString(request);
    }


    @Test
    void shouldReturn202WIthCampaignEmailSent() throws Exception {
        UUID campaignUuid = UUID.randomUUID();

        mockMvc.perform(post("/campaign/{campaignUuid}/send", campaignUuid))
                .andExpect(status().isAccepted());

        verify(campaignService).sendCampaign(campaignUuid);

    }

    @Test
    void shouldReturn400IfIsUsingNotAnUuid() throws Exception {
        String abc = "abc";

        mockMvc.perform(post("/campaign/{campaignUuid}/send", abc))
                .andExpect(status().isBadRequest());

        verify(campaignService, never()).sendCampaign(any());

    }


    @Test
    void shouldReturn201WithCampaignWhenRequestIsValid() throws Exception {
        CampaignRequest request = validRequest();
        CampaignResponseDto response = new CampaignResponseDto(
                UUID.randomUUID(), request.typologyName(), request.title(),
                request.description(), request.startDate(), request.endDate());

        when(campaignService.createCampaign(any(CampaignRequest.class), anyString())).thenReturn(response);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.campaignUuid").value(response.campaignUuid().toString()))
                .andExpect(jsonPath("$.title").value("Winter electric car promo"))
                .andExpect(jsonPath("$.typologyName").value("ELECTRICS-CAR"));
    }



    @Test
    void shouldReturn400WhenTitleIsBlank() throws Exception {
        CampaignRequest request = new CampaignRequest(
                "ELECTRICS-CAR", "", "description",
                LocalDate.now().plusDays(7), LocalDate.now().plusMonths(3));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest());

        verify(campaignService, never()).createCampaign(any(), any());
    }

    @Test
    void shouldReturn400WhenStartDateIsInThePast() throws Exception {
        CampaignRequest request = new CampaignRequest(
                "ELECTRICS-CAR", "title", "description",
                LocalDate.now().minusDays(1), LocalDate.now().plusMonths(3));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest());

        //Request never arrived at the service, client error
        verify(campaignService, never()).createCampaign(any(), any());
    }

    @Test
    void shouldReturn400WhenIdempotencyKeyIsMissing() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(validRequest())))
                .andExpect(status().isBadRequest());


        verify(campaignService, never()).createCampaign(any(), any());
    }

    @Test
    void shouldReturn400WhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content("{ \"title\": \"broken\", "))
                .andExpect(status().isBadRequest());

        verify(campaignService, never()).createCampaign(any(), any());
    }


    @Test
    void shouldReturn404WhenTypologyDoesNotExist() throws Exception {
        when(campaignService.createCampaign(any(CampaignRequest.class), anyString()))
                .thenThrow(new CampaignTypologyNotFoundException("XX"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(toJson(validRequest())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("campaign typology not found"))
                .andExpect(jsonPath("$.detail").value("Campaign typology not found with name: XX"));
    }

    @Test
    void shouldReturn400WhenStartDateIsAfterEndDate() throws Exception {
        when(campaignService.createCampaign(any(CampaignRequest.class), anyString()))
                .thenThrow(new DateOfStartException());

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(toJson(validRequest())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Date of start after date of end"));
    }

    @Test
    void shouldReturn409WhenCreationIsAlreadyInProgress() throws Exception {
        when(campaignService.createCampaign(any(CampaignRequest.class), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "campaign creation already in progress"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(toJson(validRequest())))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn500WithGenericMessageWhenUnexpectedErrorOccurs() throws Exception {
        when(campaignService.createCampaign(any(CampaignRequest.class), anyString()))
                .thenThrow(new RuntimeException("connection to db://internal-host:5432 refused"));

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(toJson(validRequest())))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"));
    }



}
