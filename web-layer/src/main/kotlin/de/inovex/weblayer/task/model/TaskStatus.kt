package de.inovex.weblayer.task.model

/**
 * Represents the current status of a task.
 * Demonstrates Kotlin enum with additional properties.
 */
enum class TaskStatus(val displayName: String, val isTerminal: Boolean) {
    TODO("To Do", false),
    IN_PROGRESS("In Progress", false),
    BLOCKED("Blocked", false),
    DONE("Done", true),
    CANCELLED("Cancelled", true);

    companion object {
        fun fromString(value: String): TaskStatus =
            entries.find { it.name.equals(value, ignoreCase = true) }
                ?: throw IllegalArgumentException("Unknown status: $value")
    }
}

