package com.inventory.service.kafka.listener;

import com.inventory.event.order.OrderCompensatedEvent;
import com.inventory.service.kafka.InventoryOrderKafkaApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCompensatedKafkaListener {

    private final InventoryOrderKafkaApplicationService inventoryOrderKafka;

    @KafkaListener(
            topics = "${app.kafka.topics.order-compensated:order-compensated}",
            groupId = "inventory-service-group",
            containerFactory = "orderCompensatedKafkaListenerContainerFactory"
    )
    public void handle(OrderCompensatedEvent event, Acknowledgment ack) {
        if (event == null) {
            ack.acknowledge();
            return;
        }
        inventoryOrderKafka.onOrderCompensated(event)
                .doFinally(signalType -> ack.acknowledge())
                .subscribe(
                        v -> log.debug("Обработано order-compensated, sagaId={}", event.getSagaId()),
                        error -> log.error("Ошибка обработки order-compensated, sagaId={}", event.getSagaId(), error)
                );
    }
}
