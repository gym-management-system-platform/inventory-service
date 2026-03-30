package com.inventory.event.inventory;


import lombok.Getter;
import lombok.experimental.SuperBuilder;


/**
 * Исходящее событие: резерв успешно выполнен (контракт для order-service, топик inventory-events).
 */
@Getter
@SuperBuilder
public class InventoryReservedEvent extends InventoryEvent {

    private final String productId;
    private final Integer quantity;
}
