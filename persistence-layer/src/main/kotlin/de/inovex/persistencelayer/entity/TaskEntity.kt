package de.inovex.persistencelayer.entity

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant

/**
 * R2DBC Entity for Task.
 * 
 * Demonstrates:
 * - Spring Data R2DBC with Kotlin data classes
 * - Simpler than JPA - no lazy loading, no entity manager
 * - Immutable design with data class
 */
@Table("tasks")
data class TaskEntity(
    @Id
    val id: Long? = null,

    val title: String,

    val description: String? = null,

    val priority: String = "MEDIUM",

    val status: String = "TODO",

    val tags: String = "",

    @Column("group_id")
    val groupId: Long? = null,

    @Column("created_at")
    val createdAt: Instant = Instant.now(),

    @Column("updated_at")
    val updatedAt: Instant = Instant.now(),

    @Column("due_date")
    val dueDate: Instant? = null
) {
    /**
     * Computed property to get tags as a Set.
     */
    val tagSet: Set<String>
        get() = if (tags.isBlank()) emptySet() else tags.split(",").map { it.trim() }.toSet()

    /**
     * Create a copy with updated timestamp.
     */
    fun withUpdatedTimestamp(): TaskEntity = copy(updatedAt = Instant.now())

    companion object {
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
