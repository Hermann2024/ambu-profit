package com.profitambu.trip.domain;

public record RouteMetrics(
        double distanceKm,
        double durationMinutes,
        String provider
) {
}
