package com.inventory.event;

import java.time.Instant;

/**
 * Входящее событие от order-service
 * Сигнал к компенсирующей транзакции — освободить резерв.
 */
public record OrderCompensatedEvent(
        String sagaId,
        String orderId,
        String reason,
        Instant createdAt
) {}
