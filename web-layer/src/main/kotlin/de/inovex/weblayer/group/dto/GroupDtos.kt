package de.inovex.weblayer.group.dto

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
 * All fields are nullable for partial updates.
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

