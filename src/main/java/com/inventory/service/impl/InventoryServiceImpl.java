package com.inventory.service.impl;


import com.inventory.entity.InventoryEntity;
import com.inventory.entity.InventoryReservationEntity;
import com.inventory.event.order.OrderCreatedEvent;
import com.inventory.repository.InventoryRepository;
import com.inventory.repository.InventoryReservationRepository;
import com.inventory.service.InventoryOutboxService;
import com.inventory.service.InventoryService;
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
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository reservationRepository;
    private final InventoryOutboxService inventoryOutboxService;
    private final TransactionalOperator transactionalOperator;

    /**
     * Резерв
     */
    @Override
    public Mono<Void> reserve(OrderCreatedEvent event) {
        return reservationRepository.findBySagaId(event.getSagaId())
                .hasElements()
                .flatMap(alreadyReserved -> {
                    if (Boolean.TRUE.equals(alreadyReserved)) {
                        log.info("order-created пропущен (идемпотентность): резерв уже есть, sagaId={}", event.getSagaId());
                        return Mono.empty();
                    }
                    return reserveWhenNoReservationYet(event);
                })
                .as(transactionalOperator::transactional)
                .then();
    }


    private Mono<Boolean> reserveWhenNoReservationYet(OrderCreatedEvent event) {
        int quantity = event.getQuantity() != null && event.getQuantity() > 0 ? event.getQuantity() : 1;
        return inventoryRepository.findByProductId(event.getProductId())
                .flatMap(inv -> tryReserve(inv, event.getSagaId(), event.getOrderId(), event.getProductId(), quantity)
                        .thenReturn(true))
                .switchIfEmpty(Mono.defer(() -> inventoryOutboxService.enqueueReserveFailed(event.getSagaId(), event.getOrderId(), event.getProductId(), quantity, "Товар не найден")
                        .thenReturn(false)));
    }

    /**
     * Компенсирующая транзакция: освобождение резерва по sagaId.
     */
    @Override
    public Mono<Void> releaseBySagaId(UUID sagaId) {
        return reservationRepository.findBySagaId(sagaId)
                .flatMap(res ->
                        inventoryRepository.findByProductId(res.getProductId())
                                .flatMap(inv -> {

                                    inv.setAvailable(inv.getAvailable() + res.getQuantity());
                                    inv.setReserved(inv.getReserved() - res.getQuantity());
                                    inv.setUpdatedAt(Instant.now());

                                    return inventoryRepository.save(inv)
                                            .then(reservationRepository.delete(res))
                                            .then(inventoryOutboxService.enqueueReleased(
                                                    sagaId, res.getProductId(), res.getQuantity()));

                                })
                )
                .then()
                .as(transactionalOperator::transactional);
    }

    private Mono<Void> tryReserve(InventoryEntity inv, UUID sagaId, UUID orderId, UUID productId, int quantity) {
        if (inv.getAvailable() < quantity) {
            return inventoryOutboxService.enqueueReserveFailed(sagaId, orderId, productId, quantity, "Недостаточно свободного остатка");
        }
        inv.setAvailable(inv.getAvailable() - quantity);
        inv.setReserved(inv.getReserved() + quantity);
        inv.setUpdatedAt(Instant.now());

        InventoryReservationEntity reservation = InventoryReservationEntity.builder()
                .sagaId(sagaId)
                .productId(productId)
                .quantity(quantity)
                .createdAt(Instant.now())
                .build();

        return inventoryRepository.save(inv)
                .then(reservationRepository.save(reservation))
                .then(inventoryOutboxService.enqueueReserved(sagaId, orderId, productId, quantity))
                .then();
    }
}
