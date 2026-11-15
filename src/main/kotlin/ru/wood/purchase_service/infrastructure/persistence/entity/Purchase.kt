package ru.wood.purchase_service.infrastructure.persistence.entity

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Table(name = "purchases")
class Purchase(

    @Id
    val id: Long? = null,

    val aggregateId: UUID,

    val title: String,

    val price: BigDecimal,

    val category: String,

    val priority: String,

    val purchased: Boolean,

    val createdAt: Instant,

    val purchasedAt: Instant?
) {
    constructor() : this(
        id = null,
        aggregateId = UUID(0, 0),
        title = "",
        price = BigDecimal.ZERO,
        category = "",
        priority = "",
        purchased = false,
        createdAt = Instant.EPOCH,
        purchasedAt = null
    )
}
