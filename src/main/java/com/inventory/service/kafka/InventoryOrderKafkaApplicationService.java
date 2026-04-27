package com.inventory.service.kafka;

import com.inventory.event.order.OrderCompensatedEvent;
import com.inventory.event.order.OrderCreatedEvent;
import reactor.core.publisher.Mono;


public interface InventoryOrderKafkaApplicationService {

    Mono<Void> onOrderCreated(OrderCreatedEvent event);

    Mono<Void> onOrderCompensated(OrderCompensatedEvent event);
}
