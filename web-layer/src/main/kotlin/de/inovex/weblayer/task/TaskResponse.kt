package de.inovex.weblayer.task

data class TaskResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val severity: TaskSeverity,
    val tags: Set<String>,
    val groupId: String?,
    val status: String = "TODO" // Default status
)