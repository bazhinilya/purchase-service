package ru.wood.purchase_service.domain.events

import java.time.Instant
import java.util.UUID

sealed class PurchaseDomainEvent(
    open val purchaseId: UUID,
    open val correlationId: String,
    open val occurredAt: Instant
)
