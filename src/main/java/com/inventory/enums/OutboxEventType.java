package com.inventory.enums;


import com.inventory.event.inventory.InventoryEvent;
import com.inventory.event.inventory.InventoryReleasedEvent;
import com.inventory.event.inventory.InventoryReserveFailedEvent;
import com.inventory.event.inventory.InventoryReservedEvent;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;


public enum OutboxEventType {
    INVENTORY_RESERVED(InventoryReservedEvent.class, "inventory-events"),
    INVENTORY_RESERVE_FAILED(InventoryReserveFailedEvent.class, "inventory-events"),
    INVENTORY_RELEASED(InventoryReleasedEvent.class, "inventory-released");

    private static final Map<Class<? extends InventoryEvent>, OutboxEventType> BY_INVENTORY_EVENT_CLASS =
            Collections.unmodifiableMap(
                    Arrays.stream(values()).collect(Collectors.toMap(OutboxEventType::inventoryEventClass, e -> e)));

    private final Class<? extends InventoryEvent> inventoryEventClass;
    private final String topicConfigKey;

    OutboxEventType(Class<? extends InventoryEvent> inventoryEventClass, String topicConfigKey) {
        this.inventoryEventClass = inventoryEventClass;
        this.topicConfigKey = topicConfigKey;
    }

    public Class<? extends InventoryEvent> inventoryEventClass() {
        return inventoryEventClass;
    }

    public String topicConfigKey() {
        return topicConfigKey;
    }

    public static OutboxEventType fromJsonTypeId(String id) {
        try {
            return valueOf(id);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестный идентификатор типа события outbox: " + id, e);
        }
    }

    public static OutboxEventType forConcreteInventoryEvent(Class<?> clazz) {
        OutboxEventType type = BY_INVENTORY_EVENT_CLASS.get(clazz);
        if (type == null) {
            throw new IllegalArgumentException("Неизвестный класс InventoryEvent: " + clazz.getName());
        }
        return type;
    }
}
