package ru.wood.purchase_service.command.model

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant
import java.util.UUID

data class PurchaseGetAllCommand(
    @JsonProperty("type") override val type: String = TYPE_PURCHASE_FETCH_ALL,
    @JsonProperty("id") override val id: UUID = UUID.randomUUID(),
    @JsonProperty("occurredAt") override val occurredAt: Instant = Instant.now(),
    @JsonProperty("aggregateId") override val aggregateId: UUID = UUID.randomUUID(),
    @JsonProperty("version") override val version: Int = 1,
    @JsonProperty("correlationId") override val correlationId: String = UUID.randomUUID().toString().uppercase()
) : PurchaseCommand()
