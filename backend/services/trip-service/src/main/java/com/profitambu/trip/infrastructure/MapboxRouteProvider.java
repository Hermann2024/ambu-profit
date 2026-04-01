package com.profitambu.trip.infrastructure;

import com.fasterxml.jackson.databind.JsonNode;
import com.profitambu.trip.domain.RouteMetrics;
import com.profitambu.trip.domain.RouteProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(name = "routing.provider", havingValue = "mapbox")
public class MapboxRouteProvider implements RouteProvider {

    private final RestClient restClient;
    private final String accessToken;

    public MapboxRouteProvider(
            @Value("${routing.mapbox.base-url:https://api.mapbox.com}") String baseUrl,
            @Value("${routing.mapbox.access-token:}") String accessToken
    ) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.accessToken = accessToken;
    }

    @Override
    public RouteMetrics route(double fromLat, double fromLon, double toLat, double toLon) {
        JsonNode response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/directions/v5/mapbox/driving/{fromLon},{fromLat};{toLon},{toLat}")
                        .queryParam("overview", "false")
                        .queryParam("access_token", accessToken)
                        .build(fromLon, fromLat, toLon, toLat))
                .retrieve()
                .body(JsonNode.class);

        JsonNode firstRoute = response.path("routes").path(0);
        double distanceKm = firstRoute.path("distance").asDouble() / 1000.0;
        double durationMinutes = firstRoute.path("duration").asDouble() / 60.0;
        return new RouteMetrics(distanceKm, durationMinutes, "mapbox");
    }
}
