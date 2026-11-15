package ru.wood.purchase_service.domain.model.events

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import ru.wood.purchase_service.infrastructure.events.model.EventEnvelope
import ru.wood.purchase_service.infrastructure.events.model.EVENT_TYPE_PURCHASE_CREATED
import ru.wood.purchase_service.infrastructure.events.model.EVENT_TYPE_PURCHASE_DELETED
import java.time.Instant
import java.util.UUID

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type",
    visible = true
)
@JsonSubTypes(
    JsonSubTypes.Type(value = PurchaseCreated::class, name = EVENT_TYPE_PURCHASE_CREATED),
    JsonSubTypes.Type(value = PurchaseDeleted::class, name = EVENT_TYPE_PURCHASE_DELETED)
)
sealed class PurchaseDomainEvent(
    open val purchaseId: UUID,
    open val correlationId: String,
    open val occurredAt: Instant
) {
    @JsonCreator
    constructor() : this(UUID(0, 0), "", Instant.EPOCH)

    abstract fun toEnvelope(): EventEnvelope
}
