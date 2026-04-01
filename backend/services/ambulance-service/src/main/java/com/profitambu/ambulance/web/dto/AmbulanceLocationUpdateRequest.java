package com.profitambu.ambulance.web.dto;

import com.profitambu.ambulance.domain.AmbulanceStatus;

public record AmbulanceLocationUpdateRequest(
        String tenantId,
        String label,
        AmbulanceStatus status,
        String zone,
        double latitude,
        double longitude,
        int profitabilityScore
) {
}
