package ru.wood.purchase_service.domain.events

import java.time.Instant
import java.util.UUID

data class PurchaseUpdated(
    override val purchaseId: UUID,
    val changedBy: String,
    override val occurredAt: Instant = Instant.now()
) : PurchaseDomainEvent(purchaseId, changedBy, occurredAt)
