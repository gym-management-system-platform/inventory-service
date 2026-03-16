package com.inventory.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Входящее событие от order-service
 */
public record OrderCreatedEvent(
        String sagaId,
        String orderId,
        BigDecimal amount,
        String productId,
        Integer quantity,
        Instant createdAt
) {}