package ru.wood.purchase_service.infrastructure.persistence.entity

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table(name = "outbox_events")
class OutboxEvent(

    @Id
    val id: Long? = null,

    @Column("aggregate_id")
    val aggregateId: UUID,

    @Column("event_type")
    val eventType: String,

    val payload: String,

    @Column("correlation_id")
    val correlationId: String,

    @Column("created_at")
    val createdAt: Instant = Instant.now(),

    @Column("published_at")
    var publishedAt: Instant? = null,

    var status: OutboxStatus = OutboxStatus.PENDING
) {
    constructor(
        aggregateId: UUID = UUID(0, 0),
        eventType: String = "",
        correlationId: String = ""
    ) : this(
        id = null,
        aggregateId = aggregateId,
        eventType = eventType,
        payload = "",
        correlationId = correlationId
    )
}
