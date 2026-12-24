package ru.wood.purchase_service.infrastructure.persistence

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
    val amount: BigDecimal,
    val category: String,
    val priority: String,
    val currency: String,
    val receiptUrl: String,
    val tags: String,
    val createdBy: String,
    val status: String,
    val createdAt: Instant,
    val updatedAt: Instant,
    val purchasedAt: Instant?
)
