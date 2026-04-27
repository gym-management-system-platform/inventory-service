package com.inventory.controller;

import com.inventory.controller.dto.CreateInventoryRequest;
import com.inventory.controller.dto.InventoryResponse;
import com.inventory.controller.dto.UpdateInventoryRequest;
import com.inventory.service.InventoryCrudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory CRUD", description = "Ручное управление строками inventory (для тестов и админки)")
public class InventoryCrudController {

    private final InventoryCrudService inventoryCrudService;

    @Operation(summary = "Список всего инвентаря")
    @GetMapping
    public Flux<InventoryResponse> list() {
        return inventoryCrudService.listAll();
    }

    @Operation(summary = "Получить инвентарь по product_id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Найдено"),
            @ApiResponse(responseCode = "404", description = "Не найдено")
    })
    @GetMapping("/{productId}")
    public Mono<InventoryResponse> get(
            @Parameter(description = "ID товара", example = "3fa85f64-5717-4562-b3fc-2c963f66afa7")
            @PathVariable UUID productId) {
        return inventoryCrudService.getByProductId(productId);
    }

    @Operation(summary = "Создать строку инвентаря")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Создано"),
            @ApiResponse(responseCode = "409", description = "Уже существует для этого productId")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<InventoryResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = CreateInventoryRequest.class))
            )
            @Valid @RequestBody CreateInventoryRequest request) {
        return inventoryCrudService.create(request);
    }

    @Operation(summary = "Обновить available / reserved")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Обновлено"),
            @ApiResponse(responseCode = "404", description = "Не найдено")
    })
    @PutMapping("/{productId}")
    public Mono<InventoryResponse> update(
            @Parameter(description = "ID товара", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateInventoryRequest request) {
        return inventoryCrudService.update(productId, request);
    }

    @Operation(summary = "Удалить строку инвентаря")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Удалено"),
            @ApiResponse(responseCode = "404", description = "Не найдено")
    })
    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(
            @Parameter(description = "ID товара", example = "3fa85f64-5717-4562-b3fc-2c963f66afa7")
            @PathVariable UUID productId) {
        return inventoryCrudService.deleteByProductId(productId);
    }
}
