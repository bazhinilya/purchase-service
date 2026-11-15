package ru.wood.purchase_service.command.model

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant
import java.util.UUID

data class PurchaseDeleteCommand(
    @JsonProperty("type") override val type: String = TYPE_PURCHASE_DELETE,
    @JsonProperty("id") override val id: UUID,
    @JsonProperty("occurredAt") override val occurredAt: Instant,
    @JsonProperty("aggregateId") override val aggregateId: UUID,
    @JsonProperty("version") override val version: Int = 1,
    @JsonProperty("correlationId") override val correlationId: String
) : PurchaseCommand()
