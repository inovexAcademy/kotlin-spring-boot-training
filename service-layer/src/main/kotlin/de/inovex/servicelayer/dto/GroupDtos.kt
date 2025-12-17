package de.inovex.servicelayer.dto

import de.inovex.servicelayer.domain.model.TaskGroup
import java.time.Instant

/**
 * Request DTO for creating a new group.
 */
data class CreateGroupRequest(
    val name: String,
    val description: String? = null,
    val color: String? = null
)

/**
 * Request DTO for updating an existing group.
 */
data class UpdateGroupRequest(
    val name: String? = null,
    val description: String? = null,
    val color: String? = null
)

/**
 * Response DTO representing a group.
 */
data class GroupResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val color: String?,
    val taskCount: Int,
    val createdAt: Instant,
    val updatedAt: Instant
)

/**
 * Extension function to convert TaskGroup entity to GroupResponse DTO.
 */
fun TaskGroup.toResponse(taskCount: Int = 0): GroupResponse = GroupResponse(
    id = id ?: throw IllegalStateException("TaskGroup must be persisted"),
    name = name,
    description = description,
    color = color,
    taskCount = taskCount,
    createdAt = createdAt,
    updatedAt = updatedAt
)

/**
 * Extension function to create TaskGroup entity from CreateGroupRequest.
 */
fun CreateGroupRequest.toEntity(): TaskGroup = TaskGroup(
    name = name,
    description = description,
    color = color
)

