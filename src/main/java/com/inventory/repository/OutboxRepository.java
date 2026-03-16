package com.inventory.repository;

import com.inventory.entity.OutboxEventEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface OutboxRepository extends ReactiveCrudRepository<OutboxEventEntity, UUID> {

    Flux<OutboxEventEntity> findTop50ByProcessedOrderByCreatedAtAsc(Boolean processed);
}
