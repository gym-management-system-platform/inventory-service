package com.inventory.event.order;

import java.math.BigDecimal;

import com.inventory.event.base.BaseEvent;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * Входящее событие от order-service
 */
@Getter
@SuperBuilder
public class OrderCreatedEvent extends BaseEvent {

    private final BigDecimal amount;
    private final String productId;
    private final Integer quantity;
}