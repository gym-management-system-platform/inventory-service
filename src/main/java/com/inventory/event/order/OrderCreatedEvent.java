package com.inventory.event.order;

import java.math.BigDecimal;
import java.util.UUID;

import com.inventory.event.base.BaseEvent;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;


@Jacksonized
@Getter
@SuperBuilder
public class OrderCreatedEvent extends BaseEvent {

    private final BigDecimal amount;
    private final UUID productId;
    private final Integer quantity;
}
