package ru.wood.purchase_service.domain.events

import java.time.Instant
import java.util.UUID

data class PurchaseDeleted(
    override val purchaseId: UUID,
    val deletedBy: String,
    override val occurredAt: Instant = Instant.now()
) : PurchaseDomainEvent(purchaseId, deletedBy, occurredAt)
