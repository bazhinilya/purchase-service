package ru.wood.purchase_service.domain.valueobject

import java.util.Collections

class Tags private constructor(val values: Set<Tag>) {

    val isEmpty: Boolean = values.isEmpty()

    fun contains(tag: Tag): Boolean = values.contains(tag)

    fun toSet(): Set<Tag> = Collections.unmodifiableSet(values)

    fun toValues(): Set<String> = values.map { it.name }.toSet()

    fun plus(other: Tags): Tags = Tags(this.values + other.values)

    companion object {
        fun of(vararg tags: Tag): Tags = Tags(tags.toSet())

        fun of(tags: Set<Tag>): Tags = Tags(tags.toSet())

        fun fromString(value: String): Tags {
            val tags = if (value.isBlank()) {
                emptySet<Tag>()
            } else {
                value.split(",")
                    .mapNotNull { str -> runCatching { Tag.from(str.trim()) }.getOrNull() }
                    .toSet()
            }
            return Tags(tags.toSet())
        }

        fun empty(): Tags = Tags(emptySet())

        /**
         * Updates existing tags based on command parameters.
         * If clearTags is true → empty set.
         * If newTags is null/blank → empty set.
         * Otherwise → parses newTags string.
         */
        fun update(existing: Tags, newTags: String?, clearTags: Boolean): Tags = when {
            clearTags -> empty()
            newTags.isNullOrBlank() -> empty()
            else -> fromString(newTags)
        }
    }

    override fun equals(other: Any?): Boolean = this === other || (other is Tags && values == other.values)

    override fun hashCode(): Int = values.hashCode()

    override fun toString(): String = values.joinToString(",") { it.name }
}
