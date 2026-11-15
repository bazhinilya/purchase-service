package ru.wood.purchase_service.infrastructure.events.model

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import java.time.Instant
import java.util.UUID

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type",
    visible = true
)
@JsonSubTypes(
    JsonSubTypes.Type(value = PurchaseCreatedEvent::class, name = EVENT_TYPE_PURCHASE_CREATED),
    JsonSubTypes.Type(value = PurchaseDeletedEvent::class, name = EVENT_TYPE_PURCHASE_DELETED)
)
sealed class EventEnvelope {
    abstract val type: String
    abstract val id: UUID
    abstract val occurredAt: Instant
    abstract val aggregateId: UUID
    abstract val correlationId: String
}
