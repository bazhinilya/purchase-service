package ru.wood.purchase_service.domain.valueobject

enum class Tag {
    FOOD,
    TRANSPORT,
    OFFICE,
    EQUIPMENT,
    TRAVEL,
    ENTERTAINMENT,
    UTILITIES,
    HEALTH,
    EDUCATION,
    OTHER;

    companion object {
        fun from(value: String): Tag = valueOf(value.uppercase().trim())

        fun from(values: Set<String>): Set<Tag> = values.mapNotNull { str ->
            runCatching { from(str) }.getOrNull()
        }.toSet()
    }
}
