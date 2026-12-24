package ru.wood.purchase_service.application.command

import java.util.UUID

@JvmInline
value class GetPurchaseCommand(
    val id: UUID
)
