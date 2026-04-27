package com.inventory.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;


@Schema(description = "Создание строки инвентаря")
public record CreateInventoryRequest(
        @Schema(description = "Доступное количество", example = "100")
        @NotNull @Min(0) Integer available,
        @Schema(description = "Уже зарезервировано", example = "0")
        @Min(0) Integer reserved
) {
}
