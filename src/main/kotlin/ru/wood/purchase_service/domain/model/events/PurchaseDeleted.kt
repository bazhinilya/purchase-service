package ru.wood.purchase_service.domain.model.events

import com.fasterxml.jackson.annotation.JsonProperty
import ru.wood.purchase_service.infrastructure.events.model.EventEnvelope
import ru.wood.purchase_service.infrastructure.events.model.PurchaseDeletedEvent
import java.time.Instant
import java.util.UUID

data class PurchaseDeleted(
    @JsonProperty("purchaseId") override val purchaseId: UUID,
    @JsonProperty("correlationId") override val correlationId: String,
    @JsonProperty("occurredAt") override val occurredAt: Instant = Instant.now()
) : PurchaseDomainEvent(purchaseId, correlationId, occurredAt) {
    override fun toEnvelope(): EventEnvelope = PurchaseDeletedEvent(
        aggregateId = purchaseId,
        correlationId = correlationId,
        occurredAt = occurredAt
    )
}
