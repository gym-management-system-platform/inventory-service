package com.inventory.service.kafka.publisher;

import com.inventory.config.InventoryOutboxTopicResolver;
import com.inventory.entity.OutboxEventEntity;
import com.inventory.outbox.OutboxEventPayloadMapper;
import com.inventory.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class InventoryOutboxPublishingService {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OutboxEventPayloadMapper outboxEventPayloadMapper;
    private final InventoryOutboxTopicResolver inventoryOutboxTopicResolver;

    public Mono<Void> publishRow(OutboxEventEntity event) {
        try {
            String payload = outboxEventPayloadMapper.toKafkaPayload(event);
            String topic = inventoryOutboxTopicResolver.resolve(event.getEventType());
            return Mono.fromFuture(kafkaTemplate.send(topic, payload).toCompletableFuture())
                    .then(markProcessed(event))
                    .onErrorResume(e -> markFailed(event, e));
        } catch (Exception e) {
            return markFailed(event, e);
        }
    }

    private Mono<Void> markProcessed(OutboxEventEntity event) {
        event.setProcessed(true);
        event.setProcessedAt(Instant.now());
        return outboxRepository.save(event).then();
    }

    private Mono<Void> markFailed(OutboxEventEntity event, Throwable error) {
        event.setLastError(error != null ? error.getMessage() : null);
        event.setRetryCount(event.getRetryCount() != null ? event.getRetryCount() + 1 : 1);
        return outboxRepository.save(event).then();
    }
}
