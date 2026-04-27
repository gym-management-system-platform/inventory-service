package com.inventory.event.order;


import com.inventory.event.base.BaseEvent;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;


@Jacksonized
@Getter
@SuperBuilder
public class OrderCompensatedEvent extends BaseEvent {

    private final String reason;
}
