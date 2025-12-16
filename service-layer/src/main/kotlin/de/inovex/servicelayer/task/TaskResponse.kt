package de.inovex.servicelayer.task

import kotlinx.serialization.Serializable

@Serializable
data class TaskResponse(
    val id: Long,
    val name: String,
    val description: String? = null,
    val severity: TaskSeverity,
    val tags: Set<String> = emptySet(),
    val groupId: String? = null,
    val status: String = "TODO" // Default status
)

