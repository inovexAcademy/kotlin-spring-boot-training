package de.inovex.persistencelayer.entity

import kotlinx.serialization.Serializable
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Version
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant

/**
 * R2DBC Entity for Task.
 * 
 * EXERCISE 3.4: Optimistic Locking
 * 
 * The @Version annotation enables optimistic locking:
 * - Spring Data automatically increments the version on each save
 * - If two concurrent updates try to save the same version, one will fail
 * - This prevents lost updates without database-level locks
 * 
 * Note: Enums are stored as Strings. After completing Exercise 3.1,
 * you could change these to use the enum types directly.
 */
@Table("tasks")
data class TaskEntity(
    @Id
    val id: Long? = null,

    /**
     * EXERCISE 3.4a: Optimistic Locking Version Field
     * 
     * This field is automatically managed by Spring Data:
     * - Starts at 0 for new entities
     * - Incremented on each successful save
     * - Used to detect concurrent modifications
     * 
     * If you try to save an entity with an outdated version,
     * Spring throws OptimisticLockingFailureException.
     */
    @Version
    val version: Long = 0,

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
    val tagSet: Set<String>
        get() = if (tags.isBlank()) emptySet() else tags.split(",").map { it.trim() }.toSet()

    fun withUpdatedTimestamp(): TaskEntity = copy(updatedAt = Instant.now())

    companion object {
        fun tagsToString(tags: Set<String>): String = tags.joinToString(",")
    }
}

/**
 * Task priority enumeration with sorting weight.
 */
@Serializable
enum class TaskPriority(val weight: Int) {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);
}

/**
 * Task status enumeration with terminal state indicator.
 */
@Serializable
enum class TaskStatus(val displayName: String, val isTerminal: Boolean) {
    TODO("To Do", false),
    IN_PROGRESS("In Progress", false),
    BLOCKED("Blocked", false),
    DONE("Done", true),
    CANCELLED("Cancelled", true);
}
