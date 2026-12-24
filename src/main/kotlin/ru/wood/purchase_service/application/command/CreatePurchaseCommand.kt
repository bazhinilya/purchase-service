package ru.wood.purchase_service.application.command

import java.math.BigDecimal
import java.util.UUID

data class CreatePurchaseCommand(
    val id: UUID = UUID.randomUUID(),
    val category: String,
    val name: String,
    val amount: BigDecimal,
    val priority: String,
    val currency: String,
    val receiptUrl: String,
    val tags: String,
    val createdBy: String
)
