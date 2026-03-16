package com.inventory.repository;

import com.inventory.entity.InventoryReservationEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface InventoryReservationRepository extends ReactiveCrudRepository<InventoryReservationEntity, UUID> {

    Flux<InventoryReservationEntity> findBySagaId(String sagaId);
}
