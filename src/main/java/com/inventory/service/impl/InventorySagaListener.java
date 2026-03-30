package com.inventory.service.impl;

import com.inventory.event.order.OrderCompensatedEvent;
import com.inventory.event.order.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Слушает события от order-service: order-created (резерв), order-compensated (освобождение).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class InventorySagaListener {

    private final InventoryServiceImpl inventoryServiceImpl;

    @KafkaListener(
            topics = "${app.kafka.topics.order-created:order-created}",
            groupId = "inventory-service-group",
            containerFactory = "orderCreatedKafkaListenerContainerFactory"
    )
    public void handleOrderCreated(OrderCreatedEvent event) {
        if (event == null) {
            return;
        }

        inventoryServiceImpl.reserve(event)
                .subscribe(
                        result -> log.debug("Successfully processed message"),
                        error -> log.error("Error processing message: {}", error.getMessage())
                );
    }

    @KafkaListener(
            topics = "${app.kafka.topics.order-compensated:order-compensated}",
            groupId = "inventory-service-group",
            containerFactory = "orderCompensatedKafkaListenerContainerFactory"
    )
    public Mono<Void> handleOrderCompensated(OrderCompensatedEvent event) {
        if (event == null) {
            return Mono.empty();
        }
        return inventoryServiceImpl.releaseBySagaId(event.getSagaId())
                .doOnSuccess(v -> log.debug("Processed order-compensated"))
                .onErrorResume(ex -> {
                    log.error("Failed to process order-compensated: sagaId={}", event.getSagaId(), ex);
                    return Mono.empty();
                });
    }
}
