package com.inventory.service.impl;

import com.inventory.entity.OutboxEventEntity;
import com.inventory.enums.OutboxAggregateType;
import com.inventory.enums.OutboxEventType;
import com.inventory.event.inventory.InventoryReleasedEvent;
import com.inventory.event.inventory.InventoryReserveFailedEvent;
import com.inventory.event.inventory.InventoryReservedEvent;
import com.inventory.outbox.OutboxEventPayloadMapper;
import com.inventory.repository.OutboxRepository;
import com.inventory.service.InventoryOutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryOutboxServiceImpl implements InventoryOutboxService {

    private final OutboxRepository outboxRepository;
    private final OutboxEventPayloadMapper outboxEventPayloadMapper;

    @Override
    public Mono<Void> enqueueReserved(UUID sagaId, UUID orderId, UUID productId, int quantity) {
        InventoryReservedEvent outEvent = InventoryReservedEvent.builder()
                .sagaId(sagaId)
                .orderId(orderId)
                .productId(productId)
                .quantity(quantity)
                .createdAt(Instant.now())
                .eventType(OutboxEventType.INVENTORY_RESERVED)
                .build();

        OutboxEventEntity outbox = OutboxEventEntity.builder()
                .aggregateType(OutboxAggregateType.INVENTORY)
                .aggregateId(productId)
                .eventType(OutboxEventType.INVENTORY_RESERVED)
                .payload(outboxEventPayloadMapper.payloadJson(outEvent))
                .sagaId(sagaId)
                .createdAt(Instant.now())
                .processed(false)
                .retryCount(0)
                .build();
        return outboxRepository.save(outbox).then();
    }

    @Override
    public Mono<Void> enqueueReserveFailed(UUID sagaId, UUID orderId, UUID productId, int quantity, String reason) {
        InventoryReserveFailedEvent outEvent = InventoryReserveFailedEvent.builder()
                .sagaId(sagaId)
                .orderId(orderId)
                .productId(productId)
                .quantity(quantity)
                .reason(reason)
                .createdAt(Instant.now())
                .eventType(OutboxEventType.INVENTORY_RESERVE_FAILED)
                .build();

        OutboxEventEntity outbox = OutboxEventEntity.builder()
                .aggregateType(OutboxAggregateType.INVENTORY)
                .aggregateId(productId)
                .eventType(OutboxEventType.INVENTORY_RESERVE_FAILED)
                .payload(outboxEventPayloadMapper.payloadJson(outEvent))
                .sagaId(sagaId)
                .createdAt(Instant.now())
                .processed(false)
                .retryCount(0)
                .build();
        return outboxRepository.save(outbox).then();
    }

    @Override
    public Mono<Void> enqueueReleased(UUID sagaId, UUID productId, int quantity) {
        InventoryReleasedEvent event = InventoryReleasedEvent.builder()
                .sagaId(sagaId)
                .productId(productId)
                .quantity(quantity)
                .createdAt(Instant.now())
                .eventType(OutboxEventType.INVENTORY_RELEASED)
                .build();

        OutboxEventEntity outbox = OutboxEventEntity.builder()
                .aggregateType(OutboxAggregateType.INVENTORY)
                .aggregateId(productId)
                .eventType(OutboxEventType.INVENTORY_RELEASED)
                .payload(outboxEventPayloadMapper.payloadJson(event))
                .sagaId(sagaId)
                .createdAt(Instant.now())
                .processed(false)
                .retryCount(0)
                .build();
        return outboxRepository.save(outbox).then();
    }
}
