package com.inventory.service;

import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Запись событий инвентаря в transactional outbox.
 */
public interface InventoryOutboxService {

    Mono<Void> enqueueReserved(UUID sagaId, UUID orderId, UUID productId, int quantity);

    Mono<Void> enqueueReserveFailed(UUID sagaId, UUID orderId, UUID productId, int quantity, String reason);

    Mono<Void> enqueueReleased(UUID sagaId, UUID productId, int quantity);
}
