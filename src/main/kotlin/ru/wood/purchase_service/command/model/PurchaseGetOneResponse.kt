package ru.wood.purchase_service.command.model

data class PurchaseGetOneResponse(
    val correlationId: String,
    val purchase: PurchaseDto?
)
