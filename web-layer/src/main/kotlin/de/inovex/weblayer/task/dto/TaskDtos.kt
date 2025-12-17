package de.inovex.weblayer.task.dto

import de.inovex.weblayer.task.model.TaskPriority
import de.inovex.weblayer.task.model.TaskStatus
import java.time.Instant

/**
 * Request DTO for creating a new task.
 * Demonstrates Kotlin data class with default values and nullable types.
 */
data class CreateTaskRequest(
    val title: String,
    val description: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val tags: Set<String> = emptySet(),
    val groupId: Long? = null,
    val dueDate: Instant? = null
)

/**
 * Request DTO for updating an existing task.
 * All fields are nullable to support partial updates.
 */
data class UpdateTaskRequest(
    val title: String? = null,
    val description: String? = null,
    val priority: TaskPriority? = null,
    val status: TaskStatus? = null,
    val tags: Set<String>? = null,
    val groupId: Long? = null,
    val dueDate: Instant? = null
)

/**
 * Response DTO representing a task.
 * Demonstrates immutable data class with computed properties.
 */
data class TaskResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val priority: TaskPriority,
    val status: TaskStatus,
    val tags: Set<String>,
    val groupId: Long?,
    val groupName: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val dueDate: Instant?
) {
    /**
     * Computed property demonstrating Kotlin's property access syntax.
     */
    val isOverdue: Boolean
        get() = dueDate?.let { it < Instant.now() && !status.isTerminal } ?: false

    val isCompleted: Boolean
        get() = status == TaskStatus.DONE
}

