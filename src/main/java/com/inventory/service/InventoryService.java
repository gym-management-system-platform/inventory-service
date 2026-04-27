package com.inventory.service;


import com.inventory.event.order.OrderCreatedEvent;
import reactor.core.publisher.Mono;

import java.util.UUID;


public interface InventoryService {

    /**
     * Резерв товара по событию OrderCreated
     */
    Mono<Void> reserve(OrderCreatedEvent event);

    /**
     * Освобождение резерва (компенсация)
     */
    Mono<Void> releaseBySagaId(UUID sagaId);
}