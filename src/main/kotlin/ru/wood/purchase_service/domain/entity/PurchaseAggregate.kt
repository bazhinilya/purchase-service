package ru.wood.purchase_service.domain.entity

import ru.wood.purchase_service.domain.valueobject.Category
import ru.wood.purchase_service.domain.valueobject.Money
import ru.wood.purchase_service.domain.valueobject.Priority
import ru.wood.purchase_service.domain.valueobject.PurchaseStatus
import ru.wood.purchase_service.domain.valueobject.ReceiptUrl
import ru.wood.purchase_service.domain.valueobject.Tags
import ru.wood.purchase_service.domain.valueobject.Title
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

class PurchaseAggregate(
    val id: UUID,
    val title: Title,
    val money: Money,
    val category: Category,
    val priority: Priority,
    val receiptUrl: ReceiptUrl,
    val tags: Tags,
    val createdBy: String,
    val status: PurchaseStatus,
    val createdAt: Instant,
    val updatedAt: Instant,
    val purchasedAt: Instant?
) {

    companion object {
        fun create(
            name: String,
            amount: BigDecimal,
            category: String,
            priority: String,
            currency: String,
            receiptUrl: String,
            tags: String,
            createdBy: String
        ): PurchaseAggregate {
            val now = Instant.now()
            return PurchaseAggregate(
                id = UUID.randomUUID(),
                title = Title.of(name),
                money = Money.of(amount, currency),
                category = Category.of(category),
                priority = Priority.of(priority),
                receiptUrl = ReceiptUrl.of(receiptUrl),
                tags = Tags.fromString(tags),
                createdBy = createdBy,
                status = PurchaseStatus.PENDING,
                createdAt = now,
                updatedAt = now,
                purchasedAt = null
            )
        }
    }

    fun markAsPurchased(changedBy: String): PurchaseAggregate {
        require(status == PurchaseStatus.PENDING || status == PurchaseStatus.APPROVED) {
            "Cannot mark purchase as purchased: current status is $status"
        }
        return PurchaseAggregate(
            id = id,
            title = title,
            money = money,
            category = category,
            priority = priority,
            receiptUrl = receiptUrl,
            tags = tags,
            createdBy = createdBy,
            status = PurchaseStatus.PURCHASED,
            createdAt = createdAt,
            updatedAt = Instant.now(),
            purchasedAt = Instant.now()
        )
    }
}
