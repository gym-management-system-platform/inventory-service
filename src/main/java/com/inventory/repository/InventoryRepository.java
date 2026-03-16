package com.inventory.repository;

import com.inventory.entity.InventoryEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface InventoryRepository extends ReactiveCrudRepository<InventoryEntity, UUID> {

    Mono<InventoryEntity> findByProductId(UUID productId);
}
