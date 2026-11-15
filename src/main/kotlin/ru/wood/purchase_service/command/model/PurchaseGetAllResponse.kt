package ru.wood.purchase_service.command.model

data class PurchaseGetAllResponse(
    val correlationId: String,
    val purchases: List<PurchaseDto>
)
