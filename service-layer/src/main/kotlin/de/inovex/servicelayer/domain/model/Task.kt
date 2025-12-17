package de.inovex.servicelayer.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant

/**
 * Task domain entity.
 * 
 * Demonstrates:
 * - Kotlin data class for immutable domain objects
 * - Spring Data R2DBC annotations
 * - Default values and nullable types
 */
@Table("tasks")
data class Task(
    @Id
    val id: Long? = null,
    val title: String,
    val description: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.TODO,
    val tags: String = "", // Stored as comma-separated values
    val groupId: Long? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val dueDate: Instant? = null
) {
    /**
     * Computed property to get tags as a Set.
     * Demonstrates Kotlin property accessors.
     */
    val tagSet: Set<String>
        get() = if (tags.isBlank()) emptySet() else tags.split(",").map { it.trim() }.toSet()

    /**
     * Factory function to create a new Task with updated timestamp.
     * Demonstrates copy() with modification.
     */
    fun withUpdatedTimestamp(): Task = copy(updatedAt = Instant.now())

    companion object {
        /**
         * Creates a Task from tags as a Set.
         */
        fun tagsToString(tags: Set<String>): String = tags.joinToString(",")
    }
}

/**
 * Task priority enumeration with sorting weight.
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

/**
 * Task status enumeration with terminal state indicator.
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

