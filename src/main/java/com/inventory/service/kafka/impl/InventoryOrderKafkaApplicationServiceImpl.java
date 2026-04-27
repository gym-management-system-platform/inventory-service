package com.inventory.service.kafka.impl;

import com.inventory.event.order.OrderCompensatedEvent;
import com.inventory.event.order.OrderCreatedEvent;
import com.inventory.service.InventoryService;
import com.inventory.service.kafka.InventoryOrderKafkaApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryOrderKafkaApplicationServiceImpl implements InventoryOrderKafkaApplicationService {

    private final InventoryService inventoryService;

    @Override
    public Mono<Void> onOrderCreated(OrderCreatedEvent event) {
        log.info("Получено order-created, sagaId={} orderId={}", event.getSagaId(), event.getOrderId());
        return inventoryService.reserve(event);
    }

    @Override
    public Mono<Void> onOrderCompensated(OrderCompensatedEvent event) {
        return inventoryService.releaseBySagaId(event.getSagaId())
                .doOnSuccess(v -> log.debug("Обработано order-compensated"))
                .onErrorResume(ex -> {
                    log.error("Ошибка обработки order-compensated, sagaId={}", event.getSagaId(), ex);
                    return Mono.empty();
                });
    }
}
