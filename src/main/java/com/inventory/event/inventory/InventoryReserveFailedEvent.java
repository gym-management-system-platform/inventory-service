package com.inventory.event.inventory;

import lombok.Getter;
import lombok.experimental.SuperBuilder;


/**
 * Исходящее событие: резерв не удался (контракт для order-service, топик inventory-events).
 */

@Getter
@SuperBuilder
public class InventoryReserveFailedEvent extends InventoryEvent {

    private final String productId;
    private final Integer quantity;
    private final String reason;
}
