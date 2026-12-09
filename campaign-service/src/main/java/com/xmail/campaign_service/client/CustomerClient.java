package com.xmail.campaign_service.client;

import com.xmail.campaign_service.dto.CustomerResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Component
public class CustomerClient {


private final RestClient restClient;

    public CustomerClient(RestClient.Builder builder,
                          @Value("${xmail.customer-service.url}") String baseUrl) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public List<CustomerResponse> getAllCustomers() {
        return restClient.get()
                .uri("/customer/allCustomerWithoutFIlter")
                .retrieve()
                .body(new ParameterizedTypeReference<List<CustomerResponse>>() {});
    }


}
