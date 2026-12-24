package ru.wood.purchase_service.infrastructure.grpc

data class ListPurchasesResponse(
    val items: List<GrpcPurchaseResponse>,
    val totalElements: Int,
    val totalPages: Int,
    val currentPage: Int,
    val pageSize: Int
)
