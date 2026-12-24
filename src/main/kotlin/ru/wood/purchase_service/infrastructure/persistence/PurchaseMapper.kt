package ru.wood.purchase_service.infrastructure.persistence

import org.springframework.stereotype.Component
import ru.wood.purchase_service.domain.entity.PurchaseAggregate
import ru.wood.purchase_service.domain.valueobject.Category
import ru.wood.purchase_service.domain.valueobject.Money
import ru.wood.purchase_service.domain.valueobject.Priority
import ru.wood.purchase_service.domain.valueobject.PurchaseStatus
import ru.wood.purchase_service.domain.valueobject.ReceiptUrl
import ru.wood.purchase_service.domain.valueobject.Tags
import ru.wood.purchase_service.domain.valueobject.Title

@Component
class PurchaseMapper {

    fun toAggregate(entity: Purchase): PurchaseAggregate {
        return PurchaseAggregate(
            id = entity.aggregateId,
            title = Title.of(entity.title),
            money = Money.of(entity.amount, entity.currency),
            category = Category.of(entity.category),
            priority = Priority.of(entity.priority),
            receiptUrl = ReceiptUrl.of(entity.receiptUrl),
            tags = Tags.fromString(entity.tags),
            createdBy = entity.createdBy,
            status = PurchaseStatus.from(entity.status),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            purchasedAt = entity.purchasedAt
        )
    }

    fun toEntity(aggregate: PurchaseAggregate): Purchase {
        return Purchase(
            aggregateId = aggregate.id,
            title = aggregate.title.value,
            amount = aggregate.money.amount,
            category = aggregate.category.value,
            priority = aggregate.priority.value,
            currency = aggregate.money.currency.value,
            receiptUrl = aggregate.receiptUrl.value,
            tags = aggregate.tags.toString(),
            createdBy = aggregate.createdBy,
            status = aggregate.status.name,
            createdAt = aggregate.createdAt,
            updatedAt = aggregate.updatedAt,
            purchasedAt = aggregate.purchasedAt
        )
    }
}
