package com.inventory.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Строка инвентаря по product_id")
public record InventoryResponse(
        @Schema(description = "Идентификатор товара", example = "3fa85f64-5717-4562-b3fc-2c963f66afa7")
        UUID productId,
        @Schema(description = "Доступно к резерву")
        Integer available,
        @Schema(description = "Зарезервировано")
        Integer reserved,
        @Schema(description = "Время последнего обновления")
        Instant updatedAt
) {
}
