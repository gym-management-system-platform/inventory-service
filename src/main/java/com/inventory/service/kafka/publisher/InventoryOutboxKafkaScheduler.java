package com.inventory.service.kafka.publisher;

import com.inventory.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryOutboxKafkaScheduler {

    private final OutboxRepository repo;
    private final InventoryOutboxPublishingService inventoryOutboxPublishingService;

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms}")
    public void pollAndPublish() {
        repo.findTop50ByProcessedOrderByCreatedAtAsc(false)
                .flatMap(inventoryOutboxPublishingService::publishRow)
                .subscribe();
    }
}
