package ru.wood.purchase_service.infrastructure.events.model

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant
import java.util.UUID

data class PurchaseDeletedEvent(
    @JsonProperty("type") override val type: String = EVENT_TYPE_PURCHASE_DELETED,
    @JsonProperty("id") override val id: UUID = UUID.randomUUID(),
    @JsonProperty("occurredAt") override val occurredAt: Instant = Instant.now(),
    @JsonProperty("aggregateId") override val aggregateId: UUID,
    @JsonProperty("correlationId") override val correlationId: String
) : EventEnvelope()
