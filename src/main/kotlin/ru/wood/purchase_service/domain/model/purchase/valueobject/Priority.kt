package ru.wood.purchase_service.domain.model.purchase.valueobject

class Priority private constructor(val value: String) {

    companion object {
        fun of(value: String): Priority = Priority(value.trim())
    }

    init {
        require(value.isNotBlank()) { "Priority must not be blank" }
    }

    override fun equals(other: Any?): Boolean = this === other || (other is Priority && value == other.value)

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value
}
