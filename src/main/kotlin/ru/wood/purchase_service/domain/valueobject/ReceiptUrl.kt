package ru.wood.purchase_service.domain.valueobject

class ReceiptUrl private constructor(val value: String) {

    companion object {
        fun of(value: String): ReceiptUrl {
            val trimmed = value.trim()
            require(trimmed.isBlank() || trimmed.startsWith("http")) { "ReceiptUrl must be a valid URL starting with http" }
            require(trimmed.length <= 2000) { "ReceiptUrl must not exceed 2000 characters" }
            return ReceiptUrl(trimmed)
        }
    }

    init {
        require(value.length <= 2000) { "ReceiptUrl must not exceed 2000 characters" }
    }

    override fun equals(other: Any?): Boolean = this === other || (other is ReceiptUrl && value == other.value)

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value
}
