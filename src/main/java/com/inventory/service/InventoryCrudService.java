package com.inventory.service;

import com.inventory.controller.dto.CreateInventoryRequest;
import com.inventory.controller.dto.InventoryResponse;
import com.inventory.controller.dto.UpdateInventoryRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface InventoryCrudService {

    Flux<InventoryResponse> listAll();

    Mono<InventoryResponse> getByProductId(UUID productId);

    Mono<InventoryResponse> create(CreateInventoryRequest request);

    Mono<InventoryResponse> update(UUID productId, UpdateInventoryRequest request);

    Mono<Void> deleteByProductId(UUID productId);
}
