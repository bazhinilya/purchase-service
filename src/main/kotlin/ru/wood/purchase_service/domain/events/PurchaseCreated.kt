package ru.wood.purchase_service.domain.events

import java.time.Instant
import java.util.UUID

data class PurchaseCreated(
    override val purchaseId: UUID,
    val createdBy: String,
    override val occurredAt: Instant = Instant.now()
) : PurchaseDomainEvent(purchaseId, createdBy, occurredAt)
