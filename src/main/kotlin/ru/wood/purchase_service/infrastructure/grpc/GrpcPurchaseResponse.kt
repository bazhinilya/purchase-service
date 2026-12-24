package ru.wood.purchase_service.infrastructure.grpc

data class GrpcPurchaseResponse(
    val id: String,
    val category: String,
    val name: String,
    val amount: Double,
    val currency: String,
    val status: String,
    val receiptUrl: String,
    val tags: String,
    val createdBy: String,
    val createdAt: String,
    val updatedAt: String
)
