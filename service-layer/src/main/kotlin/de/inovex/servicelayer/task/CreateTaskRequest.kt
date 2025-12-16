package de.inovex.servicelayer.task

import kotlinx.serialization.Serializable

@Serializable
data class CreateTaskRequest(
    val name: String,
    val description: String? = null,   // Nullable: Description is optional
    val severity: TaskSeverity, // Enum ensures valid values
    val tags: Set<String> = emptySet(), // Default to empty if null
    val groupId: String? = null        // Nullable: Task might not belong to a group
)

