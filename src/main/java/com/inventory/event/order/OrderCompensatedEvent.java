package com.inventory.event.order;

import com.inventory.event.base.BaseEvent;
import lombok.Getter;
import lombok.experimental.SuperBuilder;


/**
 * Входящее событие от order-service
 * Сигнал к компенсирующей транзакции — освободить резерв.
 */
@Getter
@SuperBuilder
public class OrderCompensatedEvent extends BaseEvent {

    private final String reason;
}
