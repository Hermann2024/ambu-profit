package com.profitambu.common.events;

import java.time.Instant;

public record SubscriptionActivatedEvent(
        String tenantId,
        String planCode,
        boolean trial,
        Instant activatedAt
) {
}
