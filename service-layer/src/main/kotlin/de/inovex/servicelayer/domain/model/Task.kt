package de.inovex.servicelayer.domain.model

import kotlinx.serialization.Serializable
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant

/**
 * Task domain entity.
 * 
 * Note: This entity is NOT @Serializable because it's for database persistence,
 * not JSON serialization. DTOs handle JSON serialization.
 */
@Table("tasks")
data class Task(
    @Id
    val id: Long? = null,
    val title: String,
    val description: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.TODO,
    val tags: String = "",
    val groupId: Long? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val dueDate: Instant? = null
) {
    val tagSet: Set<String>
        get() = if (tags.isBlank()) emptySet() else tags.split(",").map { it.trim() }.toSet()

    fun withUpdatedTimestamp(): Task = copy(updatedAt = Instant.now())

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
