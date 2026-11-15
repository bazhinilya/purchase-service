package ru.wood.purchase_service.domain.model.purchase.valueobject

import java.math.BigDecimal

class Price private constructor(val value: BigDecimal) {

    companion object {
        fun of(value: BigDecimal): Price = Price(value)
    }

    init {
        require(value > BigDecimal.ZERO) { "Price must be positive" }
        require(value.scale() <= 2) { "Price must have at most 2 decimal places" }
    }

    override fun equals(other: Any?): Boolean = this === other || (other is Price && value == other.value)

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value.toPlainString()
}
