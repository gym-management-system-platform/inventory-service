package com.inventory.event.inventory;


import com.inventory.event.base.BaseEvent;
import lombok.Getter;
import lombok.experimental.SuperBuilder;


@Getter
@SuperBuilder
public abstract class InventoryEvent extends BaseEvent {
}
