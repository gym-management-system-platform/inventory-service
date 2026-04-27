package com.inventory.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.entity.OutboxEventEntity;
import com.inventory.event.inventory.InventoryEvent;
import io.r2dbc.postgresql.codec.Json;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxEventPayloadMapper {

    private final ObjectMapper objectMapper;

    public Json payloadJson(InventoryEvent event) {
        return Json.of(writeJson(event));
    }


    public String toKafkaPayload(OutboxEventEntity entity) {
        Json payload = entity.getPayload();
        if (payload == null) {
            throw new IllegalArgumentException("Полезная нагрузка outbox отсутствует");
        }
        return payload.asString();
    }

    private String writeJson(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Не удалось сериализовать " + event.getClass().getSimpleName(), e);
        }
    }
}
