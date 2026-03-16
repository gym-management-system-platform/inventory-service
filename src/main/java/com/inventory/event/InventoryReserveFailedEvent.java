package com.inventory.event;

import java.time.Instant;

/**
 * Исходящее событие: резерв не удался (контракт для order-service, топик inventory-events).
 */
public record InventoryReserveFailedEvent(
        String sagaId,
        String orderId,
        String productId,
        Integer quantity,
        String reason,
        Instant createdAt
) {}
