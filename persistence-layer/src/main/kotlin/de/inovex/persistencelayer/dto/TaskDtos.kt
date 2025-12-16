package de.inovex.persistencelayer.dto

import de.inovex.persistencelayer.config.serialization.InstantSerializer
import de.inovex.persistencelayer.entity.TaskEntity
import de.inovex.persistencelayer.entity.TaskPriority
import de.inovex.persistencelayer.entity.TaskStatus
import kotlinx.serialization.Serializable
import java.time.Instant

/**
 * Request DTO for creating a new task.
 */
@Serializable
data class CreateTaskRequest(
    val title: String,
    val description: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val tags: Set<String> = emptySet(),
    val groupId: Long? = null,
    @Serializable(with = InstantSerializer::class)
    val dueDate: Instant? = null
)

/**
 * Request DTO for updating an existing task.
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
 * Response DTO representing a task.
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
    val isOverdue: Boolean
        get() = dueDate?.let { it < Instant.now() && !status.isTerminal } ?: false

    val isCompleted: Boolean
        get() = status == TaskStatus.DONE
}

/**
 * Extension function to convert TaskEntity to TaskResponse.
 * Note: Converts String enum fields to enum types.
 */
fun TaskEntity.toResponse(groupName: String? = null): TaskResponse = TaskResponse(
    id = id ?: throw IllegalStateException("Task must be persisted"),
    title = title,
    description = description,
    priority = TaskPriority.valueOf(priority),
    status = TaskStatus.valueOf(status),
    tags = tagSet,
    groupId = groupId,
    groupName = groupName,
    createdAt = createdAt,
    updatedAt = updatedAt,
    dueDate = dueDate
)

/**
 * Extension function to create TaskEntity from CreateTaskRequest.
 * Note: Converts enum types to String for storage.
 */
fun CreateTaskRequest.toEntity(): TaskEntity = TaskEntity(
    title = title,
    description = description,
    priority = priority.name,
    status = TaskStatus.TODO.name,
    tags = TaskEntity.tagsToString(tags),
    groupId = groupId,
    dueDate = dueDate
)
