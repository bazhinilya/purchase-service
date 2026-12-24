package ru.wood.purchase_service.domain.valueobject

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Domain value object: price + currency as a single monetary amount.
 * Encapsulates the invariant that amount and currency are inseparable.
 */
class Money private constructor(
    val amount: BigDecimal,
    val currency: Currency
) {
    val value: BigDecimal get() = amount

    companion object {
        fun of(amount: Double, currency: String): Money {
            val rounded = BigDecimal(amount).setScale(2, RoundingMode.HALF_UP)
            return of(rounded, Currency.of(currency))
        }

        fun of(amount: BigDecimal, currency: String): Money = of(amount, Currency.of(currency))

        fun of(amount: BigDecimal, currency: Currency): Money = Money(amount, currency)
    }

    override fun equals(other: Any?): Boolean = this === other || (other is Money && amount == other.amount && currency == other.currency)

    override fun hashCode(): Int = amount.hashCode() * 31 + currency.hashCode()

    override fun toString(): String = "$amount ${currency.value}"
}
