package de.inovex.weblayer.task

data class CreateTaskRequest(
    val name: String,
    val description: String?,   // Nullable: Description is optional
    val severity: TaskSeverity, // Enum ensures valid values
    val tags: Set<String> = emptySet(), // Default to empty if null
    val groupId: String?        // Nullable: Task might not belong to a group
)