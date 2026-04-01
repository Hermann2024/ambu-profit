package com.profitambu.trip.domain;

public interface RouteProvider {
    RouteMetrics route(double fromLat, double fromLon, double toLat, double toLon);
}
