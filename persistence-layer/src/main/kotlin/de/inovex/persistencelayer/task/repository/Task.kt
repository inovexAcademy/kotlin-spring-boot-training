package de.inovex.persistencelayer.task.repository

import de.inovex.persistencelayer.task.TaskSeverity
import java.time.LocalDateTime

/**
 * Domain entity representing a Task.
 * This is the internal representation used by the repository layer.
 */
data class Task(
    val id: Long,
    val name: String,
    val description: String?,
    val severity: TaskSeverity,
    val tags: Set<String>,
    val groupId: String?,
    val status: TaskStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun create(
            id: Long,
            name: String,
            description: String?,
            severity: TaskSeverity,
            tags: Set<String>,
            groupId: String?
        ): Task {
            val now = LocalDateTime.now()
            return Task(
                id = id,
                name = name,
                description = description,
                severity = severity,
                tags = tags,
                groupId = groupId,
                status = TaskStatus.TODO,
                createdAt = now,
                updatedAt = now
            )
        }
    }
}

enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE,
    CANCELLED
}

