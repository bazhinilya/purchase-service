package ru.wood.purchase_service.command.model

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
    JsonSubTypes.Type(value = PurchaseCreateCommand::class, name = TYPE_PURCHASE_CREATE),
    JsonSubTypes.Type(value = PurchaseDeleteCommand::class, name = TYPE_PURCHASE_DELETE),
    JsonSubTypes.Type(value = PurchaseGetAllCommand::class, name = TYPE_PURCHASE_FETCH_ALL),
    JsonSubTypes.Type(value = PurchaseGetOneCommand::class, name = TYPE_PURCHASE_FETCH_BY_ID)
)
sealed class PurchaseCommand {
    abstract val type: String
    abstract val id: UUID
    abstract val occurredAt: Instant
    abstract val aggregateId: UUID
    abstract val version: Int
    abstract val correlationId: String
}
