package ru.wood.purchase_service.domain.model.purchase.valueobject

class Title private constructor(val value: String) {

    companion object {
        fun of(value: String): Title = Title(value.trim())
    }

    init {
        require(value.isNotBlank()) { "Title must not be blank" }
    }

    override fun equals(other: Any?): Boolean = this === other || (other is Title && value == other.value)

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value
}
