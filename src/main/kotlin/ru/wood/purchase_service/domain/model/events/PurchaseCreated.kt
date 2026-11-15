package ru.wood.purchase_service.domain.model.events

import com.fasterxml.jackson.annotation.JsonProperty
import ru.wood.purchase_service.infrastructure.events.model.EventEnvelope
import ru.wood.purchase_service.infrastructure.events.model.PurchaseCreatedEvent
import java.time.Instant
import java.util.UUID

data class PurchaseCreated(
    @JsonProperty("purchaseId") override val purchaseId: UUID,
    @JsonProperty("correlationId") override val correlationId: String,
    @JsonProperty("occurredAt") override val occurredAt: Instant = Instant.now()
) : PurchaseDomainEvent(purchaseId, correlationId, occurredAt) {
    override fun toEnvelope(): EventEnvelope = PurchaseCreatedEvent(
        aggregateId = purchaseId,
        correlationId = correlationId,
        occurredAt = occurredAt
    )
}
