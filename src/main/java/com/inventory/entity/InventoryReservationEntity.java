package com.inventory.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Резервация по saga (для компенсирующей транзакции — знаем, что освобождать).
 */
@Table("inventory_reservation")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReservationEntity {

    @Id
    @Column("id")
    private UUID id;

    @Column("saga_id")
    private String sagaId;

    @Column("product_id")
    private UUID productId;

    @Column("quantity")
    private Integer quantity;

    @Column("created_at")
    private Instant createdAt;
}
