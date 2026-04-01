package com.profitambu.trip.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class AmbulanceClient {

    private final RestClient restClient;

    public AmbulanceClient(@Value("${clients.ambulance-service.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public List<Map<String, Object>> listAmbulances(String tenantId) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/ambulances").queryParam("tenantId", tenantId).build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
