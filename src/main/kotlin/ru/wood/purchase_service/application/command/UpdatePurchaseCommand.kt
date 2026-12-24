package ru.wood.purchase_service.application.command

import java.math.BigDecimal
import java.util.UUID

data class UpdatePurchaseCommand(
    val id: UUID,
    val category: String?,
    val name: String?,
    val amount: BigDecimal?,
    val priority: String?,
    val currency: String?,
    val receiptUrl: String?,
    val tags: String?,
    val clearTags: Boolean
)
