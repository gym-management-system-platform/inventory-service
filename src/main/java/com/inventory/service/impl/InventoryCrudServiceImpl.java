package com.inventory.service.impl;


import com.inventory.controller.dto.CreateInventoryRequest;
import com.inventory.controller.dto.InventoryResponse;
import com.inventory.controller.dto.UpdateInventoryRequest;
import com.inventory.entity.InventoryEntity;
import com.inventory.exception.InventoryNotFoundException;
import com.inventory.repository.InventoryRepository;
import com.inventory.service.InventoryCrudService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class InventoryCrudServiceImpl implements InventoryCrudService {

    private final InventoryRepository inventoryRepository;

    @Override
    public Flux<InventoryResponse> listAll() {
        return inventoryRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<InventoryResponse> getByProductId(UUID productId) {
        return requireByProductId(productId).map(this::toResponse);
    }

    @Override
    public Mono<InventoryResponse> create(CreateInventoryRequest request) {
        int reserved = request.reserved() != null ? request.reserved() : 0;
        Instant now = Instant.now();
        InventoryEntity entity = InventoryEntity.builder()
                .available(request.available())
                .reserved(reserved)
                .updatedAt(now)
                .build();
        return inventoryRepository
                .save(entity)
                .map(this::toResponse);
    }

    @Override
    public Mono<InventoryResponse> update(UUID productId, UpdateInventoryRequest request) {
        return requireByProductId(productId)
                .flatMap(entity -> {
                    entity.setAvailable(request.available());
                    entity.setReserved(request.reserved());
                    entity.setUpdatedAt(Instant.now());
                    return inventoryRepository.save(entity);
                })
                .map(this::toResponse);
    }

    @Override
    public Mono<Void> deleteByProductId(UUID productId) {
        return requireByProductId(productId).flatMap(inventoryRepository::delete);
    }

    private Mono<InventoryEntity> requireByProductId(UUID productId) {
        return inventoryRepository.findById(productId)
                .switchIfEmpty(Mono.defer(() -> Mono.error(new InventoryNotFoundException(productId))));
    }

    private InventoryResponse toResponse(InventoryEntity e) {
        return new InventoryResponse(e.getProductId(), e.getAvailable(), e.getReserved(), e.getUpdatedAt());
    }
}
