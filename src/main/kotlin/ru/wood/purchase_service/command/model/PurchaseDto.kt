package ru.wood.purchase_service.command.model

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class PurchaseDto(
    val id: UUID,
    val title: String,
    val price: BigDecimal,
    val category: String,
    val priority: String,
    val purchased: Boolean,
    val createdAt: Instant
)
