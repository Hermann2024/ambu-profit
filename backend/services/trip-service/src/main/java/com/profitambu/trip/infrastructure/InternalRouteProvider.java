package com.profitambu.trip.infrastructure;

import com.profitambu.trip.domain.RouteMetrics;
import com.profitambu.trip.domain.RouteProvider;
import org.springframework.stereotype.Component;

@Component
public class InternalRouteProvider implements RouteProvider {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double AVERAGE_SPEED_KMH = 42.0;

    @Override
    public RouteMetrics route(double fromLat, double fromLon, double toLat, double toLon) {
        double distanceKm = haversine(fromLat, fromLon, toLat, toLon);
        double durationMinutes = (distanceKm / AVERAGE_SPEED_KMH) * 60.0;
        return new RouteMetrics(distanceKm, durationMinutes, "internal");
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLon / 2), 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }
}
