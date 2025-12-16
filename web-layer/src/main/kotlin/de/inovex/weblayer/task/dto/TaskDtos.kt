package de.inovex.weblayer.task.dto

import de.inovex.weblayer.config.serialization.InstantSerializer
import de.inovex.weblayer.task.model.TaskPriority
import de.inovex.weblayer.task.model.TaskStatus
import kotlinx.serialization.Serializable
import java.time.Instant

/**
 * Request DTO for creating a new task.
 * 
 * The @Serializable annotation enables kotlinx-serialization.
 * @Serializable(with = ...) specifies custom serializers for types
 * that kotlinx-serialization doesn't support natively (like Instant).
 */
@Serializable
data class CreateTaskRequest(
    val title: String,
    val description: String? = null,
    val priority: TaskPriority = TaskPriority.PLACEHOLDER, // Change to MEDIUM after 1.1
    val tags: Set<String> = emptySet(),
    val groupId: Long? = null,
    @Serializable(with = InstantSerializer::class)
    val dueDate: Instant? = null
)

/**
 * Request DTO for updating an existing task.
 * All fields nullable to support partial updates.
 */
@Serializable
data class UpdateTaskRequest(
    val title: String? = null,
    val description: String? = null,
    val priority: TaskPriority? = null,
    val status: TaskStatus? = null,
    val tags: Set<String>? = null,
    val groupId: Long? = null,
    @Serializable(with = InstantSerializer::class)
    val dueDate: Instant? = null
)

/**
 * EXERCISE 1.3: Task Response DTO with Computed Properties
 * 
 * Implement two computed properties using custom getters.
 * 
 * Note: @Transient excludes computed properties from serialization.
 * 
 * Hints:
 * - Computed properties use: val name: Type get() = expression
 * - Use safe call operator ?. with let {} for nullable values
 * - Elvis operator ?: provides a default when left side is null
 */
@Serializable
data class TaskResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val priority: TaskPriority,
    val status: TaskStatus,
    val tags: Set<String>,
    val groupId: Long?,
    val groupName: String?,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant,
    @Serializable(with = InstantSerializer::class)
    val dueDate: Instant?
) {
    /**
     * TODO: Returns true if task is past due and not yet finished.
     * Consider: Is there a due date? Is it in the past? Is the status terminal?
     */
    val isOverdue: Boolean
        get() = TODO("Exercise 1.3: Implement isOverdue")

    /**
     * TODO: Returns true if the task status is DONE.
     */
    val isCompleted: Boolean
        get() = TODO("Exercise 1.3: Implement isCompleted")
}
