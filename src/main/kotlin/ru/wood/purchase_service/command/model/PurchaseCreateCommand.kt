package ru.wood.purchase_service.command.model

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class PurchaseCreateCommand(
    @JsonProperty("type") override val type: String = TYPE_PURCHASE_CREATE,
    @JsonProperty("id") override val id: UUID,
    @JsonProperty("occurredAt") override val occurredAt: Instant,
    @JsonProperty("aggregateId") override val aggregateId: UUID,
    @JsonProperty("version") override val version: Int = 1,
    @JsonProperty("correlationId") override val correlationId: String,
    @JsonProperty("payload") val payload: PurchaseCreatePayload
) : PurchaseCommand()

data class PurchaseCreatePayload(
    val title: String,
    val price: BigDecimal,
    val category: String,
    val priority: String
)
