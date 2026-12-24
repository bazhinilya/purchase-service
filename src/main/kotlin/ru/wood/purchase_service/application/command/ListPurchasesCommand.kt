package ru.wood.purchase_service.application.command

data class ListPurchasesCommand(
    val page: Int,
    val size: Int,
    val sort: String
)
