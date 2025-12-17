package de.inovex.weblayer.task.model

/**
 * Represents the priority level of a task.
 * Demonstrates Kotlin enum with ordinal-based comparison.
 */
enum class TaskPriority(val weight: Int) {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    companion object {
        fun fromString(value: String): TaskPriority =
            entries.find { it.name.equals(value, ignoreCase = true) }
                ?: throw IllegalArgumentException("Unknown priority: $value")
    }
}

