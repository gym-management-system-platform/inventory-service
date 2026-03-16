package com.inventory.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Сущность инвентаря. При переносе в микросервис inventory-service оставить как есть.
 */
@Table("inventory")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryEntity {

    @Id
    private UUID productId;

    private Integer available;

    private Integer reserved;

    private Instant updatedAt;
}
