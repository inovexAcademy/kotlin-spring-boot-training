package de.inovex.weblayer.group.dto

import de.inovex.weblayer.config.serialization.InstantSerializer
import kotlinx.serialization.Serializable
import java.time.Instant

/**
 * Request DTO for creating a new group.
 */
@Serializable
data class CreateGroupRequest(
    val name: String,
    val description: String? = null,
    val color: String? = null
)

/**
 * Request DTO for updating an existing group.
 * All fields nullable for partial updates.
 */
@Serializable
data class UpdateGroupRequest(
    val name: String? = null,
    val description: String? = null,
    val color: String? = null
)

/**
 * Response DTO representing a group.
 */
@Serializable
data class GroupResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val color: String?,
    val taskCount: Int,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant
)
