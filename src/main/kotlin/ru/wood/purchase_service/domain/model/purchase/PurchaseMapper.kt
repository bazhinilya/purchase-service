package ru.wood.purchase_service.domain.model.purchase

import org.springframework.stereotype.Component
import ru.wood.purchase_service.command.model.PurchaseDto
import ru.wood.purchase_service.command.model.PurchaseGetAllResponse
import ru.wood.purchase_service.command.model.PurchaseGetOneResponse
import ru.wood.purchase_service.infrastructure.persistence.entity.Purchase
import java.math.BigDecimal

@Component
class PurchaseMapper {

    fun toAggregate(entity: Purchase): PurchaseAggregate {
        return PurchaseAggregate(
            id = entity.aggregateId,
            title = entity.title,
            price = entity.price,
            category = entity.category,
            priority = entity.priority,
            correlationId = ""
        )
    }

    fun toEntity(aggregate: PurchaseAggregate): Purchase {
        return Purchase(
            aggregateId = aggregate.id,
            title = aggregate.title.value,
            price = aggregate.price.value,
            category = aggregate.category.value,
            priority = aggregate.priority.value,
            purchased = aggregate.purchased,
            createdAt = aggregate.createdAt,
            purchasedAt = aggregate.purchasedAt
        )
    }

    fun toDto(entity: Purchase): PurchaseDto {
        return PurchaseDto(
            id = entity.aggregateId,
            title = entity.title,
            price = entity.price,
            category = entity.category,
            priority = entity.priority,
            purchased = entity.purchased,
            createdAt = entity.createdAt
        )
    }
}
