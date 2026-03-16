package com.inventory.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.event.OrderCompensatedEvent;
import com.inventory.event.OrderCreatedEvent;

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

    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${app.kafka.topics.order-created:order-created}",
            groupId = "inventory-service-group"
    )
    public void handleOrderCreated(String message) {
        if (message == null || message.isBlank()) {
            return;
        }

        parseOrderCreated(message)
                .flatMap(inventoryService::reserve)
                .subscribe(
                        result -> log.debug("Successfully processed message"),
                        error -> log.error("Error processing message: {}", error.getMessage())
                );
    }

    @KafkaListener(
            topics = "${app.kafka.topics.order-compensated:order-compensated}",
            groupId = "inventory-service-group"
    )
    public Mono<Void> handleOrderCompensated(String message) {
        if (message == null || message.isBlank()) {
            return Mono.empty();
        }
        return parseOrderCompensated(message)
                .flatMap(event -> inventoryService.releaseBySagaId(event.sagaId()))
                .doOnSuccess(v -> log.debug("Processed order-compensated"))
                .onErrorResume(ex -> {
                    log.error("Failed to process order-compensated: {}", message, ex);
                    return Mono.empty();
                });
    }

    private Mono<OrderCreatedEvent> parseOrderCreated(String message) {
        return Mono.fromCallable(() -> objectMapper.readValue(message, OrderCreatedEvent.class))
                .onErrorResume(e -> {
                    log.warn("Could not parse order-created: {}", message, e);
                    return Mono.empty();
                });
    }

    private Mono<OrderCompensatedEvent> parseOrderCompensated(String message) {
        return Mono.fromCallable(() -> objectMapper.readValue(message, OrderCompensatedEvent.class))
                .onErrorResume(e -> {
                    log.warn("Could not parse order-compensated: {}", message, e);
                    return Mono.empty();
                });
    }
}
