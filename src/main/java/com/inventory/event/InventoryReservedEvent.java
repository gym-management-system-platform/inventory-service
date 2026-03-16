package com.inventory.event;


import java.time.Instant;


/**
 * Исходящее событие: резерв успешно выполнен (контракт для order-service, топик inventory-events).
 */
public record InventoryReservedEvent(
        String sagaId,
        String orderId,
        String productId,
        Integer quantity,
        Instant createdAt
) {
}
