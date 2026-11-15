package ru.wood.purchase_service.domain.model.purchase.valueobject

class Category private constructor(val value: String) {

    companion object {
        fun of(value: String): Category = Category(value.trim())
    }

    init {
        require(value.isNotBlank()) { "Category must not be blank" }
    }

    override fun equals(other: Any?): Boolean = this === other || (other is Category && value == other.value)

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value
}
