package com.profitambu.common.events;

import java.math.BigDecimal;
import java.time.Instant;

public record TripProfitUpdatedEvent(
        String tenantId,
        String tripId,
        String ambulanceId,
        String employeeId,
        BigDecimal revenue,
        BigDecimal fuelCost,
        BigDecimal laborCost,
        BigDecimal variableCost,
        BigDecimal profit,
        Instant updatedAt
) {
}
