package com.inventory.service;


import com.inventory.entity.InventoryEntity;
import com.inventory.entity.InventoryReservationEntity;
import com.inventory.entity.OutboxEventEntity;
import com.inventory.enums.OutboxAggregateType;
import com.inventory.enums.OutboxEventType;
import com.inventory.event.InventoryReleasedEvent;
import com.inventory.event.InventoryReserveFailedEvent;
import com.inventory.event.InventoryReservedEvent;
import com.inventory.event.OrderCreatedEvent;
import com.inventory.repository.InventoryRepository;
import com.inventory.repository.InventoryReservationRepository;
import com.inventory.repository.OutboxRepository;
import com.inventory.serialize.EventSerializer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;


/**
 * Резерв и освобождение инвентаря.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository reservationRepository;
    private final OutboxRepository outboxRepository;
    private final EventSerializer serializer;
    private final TransactionalOperator transactionalOperator;

    /**
     * Резерв по событию order-created: в одной транзакции обновление inventory + запись резерва
     */
    public Mono<Void> reserve(OrderCreatedEvent event) {
        UUID productId = UUID.fromString(event.productId());
        int quantity = event.quantity() != null && event.quantity() > 0 ? event.quantity() : 1;

        return inventoryRepository.findByProductId(productId)
                .flatMap(inv -> tryReserve(inv, event.sagaId(), event.orderId(), productId, quantity))
                .switchIfEmpty(Mono.defer(() -> publishReserveFailed(event.sagaId(), event.orderId(), productId, quantity, "Product not found")))
                .as(transactionalOperator::transactional)
                .then();
    }

    /**
     * Компенсирующая транзакция: освобождение резерва по sagaId (по событию order-compensated).
     */
    public Mono<Void> releaseBySagaId(String sagaId) {
        return reservationRepository.findBySagaId(sagaId)
                .flatMap(res ->
                        inventoryRepository.findByProductId(res.getProductId())
                                .flatMap(inv -> {

                                    inv.setAvailable(inv.getAvailable() + res.getQuantity());
                                    inv.setReserved(inv.getReserved() - res.getQuantity());
                                    inv.setUpdatedAt(Instant.now());

                                    InventoryReleasedEvent event =
                                            new InventoryReleasedEvent(
                                                    sagaId,
                                                    null,
                                                    res.getProductId().toString(),
                                                    res.getQuantity(),
                                                    Instant.now()
                                            );

                                    OutboxEventEntity outbox =
                                            OutboxEventEntity.builder()
                                                    .aggregateType(OutboxAggregateType.INVENTORY)
                                                    .aggregateId(res.getProductId().toString())
                                                    .eventType(OutboxEventType.INVENTORY_RELEASED)
                                                    .payload(serializer.toJson(event))
                                                    .sagaId(sagaId)
                                                    .createdAt(Instant.now())
                                                    .processed(false)
                                                    .retryCount(0)
                                                    .build();

                                    return inventoryRepository.save(inv)
                                            .then(reservationRepository.delete(res))
                                            .then(outboxRepository.save(outbox));

                                })
                )
                .then()
                .as(transactionalOperator::transactional);
    }

    private Mono<Void> tryReserve(InventoryEntity inv, String sagaId, String orderId, UUID productId, int quantity) {
        if (inv.getAvailable() < quantity) {
            return publishReserveFailed(sagaId, orderId, productId, quantity, "Insufficient available quantity");
        }
        inv.setAvailable(inv.getAvailable() - quantity);
        inv.setReserved(inv.getReserved() + quantity);
        inv.setUpdatedAt(Instant.now());

        InventoryReservationEntity reservation = InventoryReservationEntity.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .productId(productId)
                .quantity(quantity)
                .createdAt(Instant.now())
                .build();

        InventoryReservedEvent outEvent = new InventoryReservedEvent(
                sagaId, orderId, productId.toString(), quantity, Instant.now()
        );

        OutboxEventEntity outbox = OutboxEventEntity.builder()
                .id(UUID.randomUUID())
                .aggregateType(OutboxAggregateType.INVENTORY)
                .aggregateId(productId.toString())
                .eventType(OutboxEventType.INVENTORY_RESERVED)
                .payload(serializer.toJson(outEvent))
                .sagaId(sagaId)
                .createdAt(Instant.now())
                .processed(false)
                .retryCount(0)
                .build();

        return inventoryRepository.save(inv)
                .then(reservationRepository.save(reservation))
                .then(outboxRepository.save(outbox))
                .then();
    }

    private Mono<Void> publishReserveFailed(String sagaId, String orderId, UUID productId, int quantity, String reason) {
        InventoryReserveFailedEvent outEvent = new InventoryReserveFailedEvent(
                sagaId,
                orderId,
                productId.toString(),
                quantity,
                reason,
                Instant.now()
        );


        OutboxEventEntity outbox = OutboxEventEntity.builder()
                .aggregateType(OutboxAggregateType.INVENTORY)
                .aggregateId(productId.toString())
                .eventType(OutboxEventType.INVENTORY_RESERVE_FAILED)
                .payload(serializer.toJson(outEvent))
                .sagaId(sagaId)
                .createdAt(Instant.now())
                .processed(false)
                .retryCount(0)
                .build();

        return outboxRepository.save(outbox).then();
    }
}
