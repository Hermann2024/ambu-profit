package com.profitambu.common.events;

import java.time.Instant;

public record AlertGeneratedEvent(
        String tenantId,
        String severity,
        String title,
        String message,
        Instant createdAt
) {
}
