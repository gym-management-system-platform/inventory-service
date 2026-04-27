package com.inventory.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Обновление available / reserved")
public record UpdateInventoryRequest(
        @Schema(description = "Доступно к резерву", example = "50")
        @NotNull @Min(0) Integer available,
        @Schema(description = "Зарезервировано", example = "10")
        @NotNull @Min(0) Integer reserved
) {
}
