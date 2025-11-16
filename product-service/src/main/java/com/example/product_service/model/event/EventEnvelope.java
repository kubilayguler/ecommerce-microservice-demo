package com.example.product_service.model.event;

import java.time.Instant;
import java.time.LocalDateTime;


public record EventEnvelope<T>(
        String eventType,
        String eventId,
        String productId,
        T payload,
        Instant occurredAt
) {}
