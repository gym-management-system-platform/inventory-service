package com.inventory.service.impl;


import com.inventory.entity.OutboxEventEntity;
import com.inventory.enums.OutboxEventType;
import com.inventory.outbox.OutboxEventPayloadMapper;
import com.inventory.config.property.KafkaProperties;
import com.inventory.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;


/**
 * Публикует события из inventory outbox в Kafka (inventory-events).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryOutboxProcessor {

    private final OutboxRepository repo;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final OutboxEventPayloadMapper outboxEventPayloadMapper;
    private final KafkaProperties kafkaProperties;

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms}")
    public void process() {
        repo.findTop50ByProcessedOrderByCreatedAtAsc(false)
                .flatMap(this::publishEvent)
                .subscribe();
    }

    private Mono<Void> publishEvent(OutboxEventEntity event) {
        try {
            Object payload = outboxEventPayloadMapper.toKafkaPayload(event);
            String topic = resolveTopic(event.getEventType());

            return Mono.fromFuture(kafkaTemplate.send(topic, payload).toCompletableFuture())
                    .then(markProcessed(event))
                    .onErrorResume(e -> markFailed(event, e));
        } catch (Exception e) {
            return markFailed(event, e);
        }
    }

    private String resolveTopic(OutboxEventType eventType) {
        String eventKey;
        if (eventType == OutboxEventType.INVENTORY_RELEASED) {
            eventKey = "inventory-released";
        } else {
            eventKey = "inventory-events";
        }

        String topic = kafkaProperties.getTopics().get(eventKey);
        if (topic == null || topic.isBlank()) {
            log.warn("Kafka topic for key '{}' is not configured, falling back to key name", eventKey);
            return eventKey;
        }
        return topic;
    }

    private Mono<Void> markProcessed(OutboxEventEntity event) {
        event.setProcessed(true);
        event.setProcessedAt(Instant.now());
        return repo.save(event).then();
    }

    private Mono<Void> markFailed(OutboxEventEntity event, Throwable error) {
        event.setLastError(error != null ? error.getMessage() : null);
        event.setRetryCount(event.getRetryCount() != null ? event.getRetryCount() + 1 : 1);
        return repo.save(event).then();
    }
}
