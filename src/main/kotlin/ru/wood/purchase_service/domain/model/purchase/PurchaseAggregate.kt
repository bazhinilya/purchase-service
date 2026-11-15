package ru.wood.purchase_service.domain.model.purchase

import ru.wood.purchase_service.domain.model.events.PurchaseCreated
import ru.wood.purchase_service.domain.model.events.PurchaseDeleted
import ru.wood.purchase_service.domain.model.events.PurchaseDomainEvent
import ru.wood.purchase_service.domain.model.purchase.valueobject.Category
import ru.wood.purchase_service.domain.model.purchase.valueobject.Price
import ru.wood.purchase_service.domain.model.purchase.valueobject.Priority
import ru.wood.purchase_service.domain.model.purchase.valueobject.Title
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

class PurchaseAggregate(
    val id: UUID,
    val title: Title,
    val price: Price,
    val category: Category,
    val priority: Priority,
    val purchased: Boolean,
    val createdAt: Instant,
    val purchasedAt: Instant?,
    val domainEvents: MutableList<PurchaseDomainEvent> = mutableListOf()
) {
    constructor(
        id: UUID,
        title: String,
        price: BigDecimal,
        category: String,
        priority: String,
        correlationId: String
    ) : this(
        id = id,
        title = Title.of(title),
        price = Price.of(price),
        category = Category.of(category),
        priority = Priority.of(priority),
        purchased = false,
        createdAt = Instant.now(),
        purchasedAt = null
    ) {
        this.domainEvents.add(
            PurchaseCreated(id, correlationId, Instant.now())
        )
    }

    fun markDeleted(correlationId: String) {
        this.domainEvents.add(
            PurchaseDeleted(id, correlationId, Instant.now())
        )
    }

    fun clearDomainEvents() {
        this.domainEvents.clear()
    }

    fun isDeleted(): Boolean = domainEvents.any { it is PurchaseDeleted }
}
