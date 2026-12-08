package com.xmail.campaign_service.controller;

import com.xmail.campaign_service.TestcontainersConfiguration;
import com.xmail.campaign_service.dto.CampaignRequest;
import com.xmail.campaign_service.dto.CampaignResponseDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest()
@AutoConfigureMockMvc
public class CampaignControllerIntegrationTest {

    static final String IDEMPOTENCY_KEY = "8d3f2c71-5b9e-4a6d-b0e4-2f7a91c6e358";
    private static final String IDEMPOTENCY_PREFIX = "idempotency:campaign:create:";


    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @Autowired
    JdbcTemplate jdbcTemplate;



    @AfterEach
    public void afterEach(){
        stringRedisTemplate.delete(IDEMPOTENCY_PREFIX+IDEMPOTENCY_KEY);
    }

    private String campaignRequestJson() {
        CampaignRequest request = new CampaignRequest(
                "ELECTRICS-CAR",
                "Winter electric car promo",
                "Discounts on electric cars for the winter season",
                LocalDate.now().plusDays(7),
                LocalDate.now().plusMonths(3));

        return jsonMapper.writeValueAsString(request);
    }

    @Test
    @Transactional
    void test_shouldCreateNewCampaign() throws Exception {

        mockMvc.perform(post("/campaign/create").contentType(MediaType.APPLICATION_JSON).header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(campaignRequestJson()))
                .andExpect(status().isCreated());

    }


    @Test
    @Transactional
    void test_pressCreateCompaingTwoTimeWillNotCreateIdempotency() throws Exception {

        String firstBody = mockMvc.perform(post("/campaign/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(campaignRequestJson()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        CampaignResponseDto created = jsonMapper.readValue(firstBody, CampaignResponseDto.class);

        String storedInRedis = stringRedisTemplate.opsForValue().get(IDEMPOTENCY_PREFIX + IDEMPOTENCY_KEY);
        CampaignResponseDto stored = jsonMapper.readValue(storedInRedis, CampaignResponseDto.class);
        assertEquals(created, stored);

        mockMvc.perform(post("/campaign/create").contentType(MediaType.APPLICATION_JSON).header("Idempotency-Key", IDEMPOTENCY_KEY)
                        .content(campaignRequestJson()))
                .andExpect(status().isCreated());

        int numberOfCampaign = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM advertising_campaign WHERE advertising_campaign_name = 'Winter electric car promo'", Integer.class);
        assertEquals(1,numberOfCampaign);


    }



}
