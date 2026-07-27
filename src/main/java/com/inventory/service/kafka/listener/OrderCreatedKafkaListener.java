package com.inventory.service.kafka.listener;

import com.inventory.event.order.OrderCreatedEvent;
import com.inventory.service.kafka.InventoryOrderKafkaApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedKafkaListener {

    private final InventoryOrderKafkaApplicationService inventoryOrderKafka;

    @KafkaListener(
            topics = "${app.kafka.listener.order-created.topic}",
            groupId = "${app.kafka.listener.order-created.group-id}",
            containerFactory = "${app.kafka.listener.order-created.container-factory}",
            batch = "${app.kafka.listener.order-created.batch-mode}",
            concurrency = "${app.kafka.listener.order-created.concurrency}"
    )
    public void handle(OrderCreatedEvent event, Acknowledgment ack) {
        if (event == null) {
            ack.acknowledge();
            return;
        }
        inventoryOrderKafka.onOrderCreated(event)
                .doFinally(signalType -> ack.acknowledge())
                .subscribe(
                        v -> log.debug("Успешно обработано order-created"),
                        error -> log.error("Ошибка обработки order-created", error)
                );
    }
}
