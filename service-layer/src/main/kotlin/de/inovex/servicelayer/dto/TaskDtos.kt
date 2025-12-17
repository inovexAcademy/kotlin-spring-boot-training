package de.inovex.servicelayer.dto

import de.inovex.servicelayer.domain.model.Task
import de.inovex.servicelayer.domain.model.TaskPriority
import de.inovex.servicelayer.domain.model.TaskStatus
import java.time.Instant

/**
 * Request DTO for creating a new task.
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
 * All fields nullable for partial updates.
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
    val isOverdue: Boolean
        get() = dueDate?.let { it < Instant.now() && !status.isTerminal } ?: false

    val isCompleted: Boolean
        get() = status == TaskStatus.DONE
}

/**
 * Extension function to convert Task entity to TaskResponse DTO.
 * 
 * Demonstrates Kotlin extension functions for clean mapping.
 */
fun Task.toResponse(groupName: String? = null): TaskResponse = TaskResponse(
    id = id ?: throw IllegalStateException("Task must be persisted"),
    title = title,
    description = description,
    priority = priority,
    status = status,
    tags = tagSet,
    groupId = groupId,
    groupName = groupName,
    createdAt = createdAt,
    updatedAt = updatedAt,
    dueDate = dueDate
)

/**
 * Extension function to create Task entity from CreateTaskRequest.
 */
fun CreateTaskRequest.toEntity(): Task = Task(
    title = title,
    description = description,
    priority = priority,
    status = TaskStatus.TODO,
    tags = Task.tagsToString(tags),
    groupId = groupId,
    dueDate = dueDate
)

