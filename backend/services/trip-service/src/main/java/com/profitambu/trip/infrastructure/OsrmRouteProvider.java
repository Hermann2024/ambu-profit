package com.profitambu.trip.infrastructure;

import com.fasterxml.jackson.databind.JsonNode;
import com.profitambu.trip.domain.RouteMetrics;
import com.profitambu.trip.domain.RouteProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(name = "routing.provider", havingValue = "osrm")
public class OsrmRouteProvider implements RouteProvider {

    private final RestClient restClient;

    public OsrmRouteProvider(@Value("${routing.osrm.base-url:https://router.project-osrm.org}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public RouteMetrics route(double fromLat, double fromLon, double toLat, double toLon) {
        JsonNode response = restClient.get()
                .uri("/route/v1/driving/{fromLon},{fromLat};{toLon},{toLat}?overview=false",
                        fromLon, fromLat, toLon, toLat)
                .retrieve()
                .body(JsonNode.class);

        JsonNode firstRoute = response.path("routes").path(0);
        double distanceKm = firstRoute.path("distance").asDouble() / 1000.0;
        double durationMinutes = firstRoute.path("duration").asDouble() / 60.0;
        return new RouteMetrics(distanceKm, durationMinutes, "osrm");
    }
}
