package com.inventory.exception;

import java.util.UUID;

/**
 * Нет записи инвентаря по идентификатору товара / сущности.
 */
public final class InventoryNotFoundException extends RuntimeException {

    public InventoryNotFoundException(UUID productId) {
        super("Инвентарь не найден: " + productId);
    }
}
