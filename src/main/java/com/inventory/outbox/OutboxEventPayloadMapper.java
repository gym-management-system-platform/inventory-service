package com.inventory.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.entity.OutboxEventEntity;
import com.inventory.event.inventory.InventoryReleasedEvent;
import com.inventory.event.inventory.InventoryReserveFailedEvent;
import com.inventory.event.inventory.InventoryReservedEvent;
import io.r2dbc.postgresql.codec.Json;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxEventPayloadMapper {

    private final ObjectMapper objectMapper;

    public Json payloadJson(InventoryReservedEvent event) {
        return Json.of(writeJson(event));
    }

    public Json payloadJson(InventoryReserveFailedEvent event) {
        return Json.of(writeJson(event));
    }

    public Json payloadJson(InventoryReleasedEvent event) {
        return Json.of(writeJson(event));
    }

    /**
     * Объект для {@link org.springframework.kafka.core.KafkaTemplate}: в топик уходит через {@link org.springframework.kafka.support.serializer.JsonSerializer}.
     */
    public Object toKafkaPayload(OutboxEventEntity entity) {
        String raw = entity.getPayload() != null ? entity.getPayload().asString() : null;
        return switch (entity.getEventType()) {
            case INVENTORY_RESERVED -> readValue(raw, InventoryReservedEvent.class);
            case INVENTORY_RESERVE_FAILED -> readValue(raw, InventoryReserveFailedEvent.class);
            case INVENTORY_RELEASED -> readValue(raw, InventoryReleasedEvent.class);
        };
    }

    private String writeJson(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize " + event.getClass().getSimpleName(), e);
        }
    }

    private <T> T readValue(String json, Class<T> type) {
        if (json == null) {
            throw new IllegalArgumentException("Outbox payload is null for type " + type.getSimpleName());
        }
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize outbox payload to " + type.getSimpleName(), e);
        }
    }
}
