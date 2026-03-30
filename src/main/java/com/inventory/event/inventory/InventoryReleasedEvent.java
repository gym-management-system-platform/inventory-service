package com.inventory.event.inventory;


import lombok.Getter;
import lombok.experimental.SuperBuilder;


@Getter
@SuperBuilder
public class InventoryReleasedEvent extends InventoryEvent {

    private final String productId;
    private final Integer quantity;
}
