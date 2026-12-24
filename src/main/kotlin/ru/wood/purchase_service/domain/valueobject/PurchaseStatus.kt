package ru.wood.purchase_service.domain.valueobject

enum class PurchaseStatus {
    PENDING,
    APPROVED,
    REJECTED,
    PURCHASED,
    DELETED;

    companion object {
        fun from(value: String): PurchaseStatus = valueOf(value.uppercase().trim())
    }
}
