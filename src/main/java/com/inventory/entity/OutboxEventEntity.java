package com.inventory.entity;

import com.inventory.enums.OutboxAggregateType;
import com.inventory.enums.OutboxEventType;
import io.r2dbc.postgresql.codec.Json;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("inventory_outbox_event")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEventEntity {

    @Id
    @Column("id")
    private UUID id;

    @Column("aggregate_type")
    private OutboxAggregateType aggregateType;

    @Column("aggregate_id")
    private String aggregateId;

    @Column("event_type")
    private OutboxEventType eventType;

    @Column("payload")
    private Json payload;

    @Column("saga_id")
    private String sagaId;

    @Column("created_at")
    private Instant createdAt;

    @Column("processed")
    private Boolean processed;

    @Column("processed_at")
    private Instant processedAt;

    @Column("retry_count")
    private Integer retryCount;

    @Column("last_error")
    private String lastError;
}
