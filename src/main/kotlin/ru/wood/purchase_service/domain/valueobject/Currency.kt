package ru.wood.purchase_service.domain.valueobject

class Currency private constructor(val value: String) {

    companion object {
        fun of(value: String): Currency = Currency(value.trim().uppercase())
    }

    init {
        require(value.isNotBlank()) { "Currency must not be blank" }
        require(value.length <= 10) { "Currency code must not exceed 10 characters" }
    }

    override fun equals(other: Any?): Boolean = this === other || (other is Currency && value == other.value)

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value
}
