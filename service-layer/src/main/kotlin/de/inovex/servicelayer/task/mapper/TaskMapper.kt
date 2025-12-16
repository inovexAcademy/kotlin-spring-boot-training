package de.inovex.servicelayer.task.mapper

import de.inovex.servicelayer.task.CreateTaskRequest
import de.inovex.servicelayer.task.TaskResponse
import de.inovex.servicelayer.task.repository.Task
import de.inovex.servicelayer.task.repository.TaskStatus

/**
 * Mapper functions for converting between domain entities and DTOs.
 * Uses Kotlin extension functions for clean, idiomatic mapping.
 */

/**
 * Converts a CreateTaskRequest to a Task entity.
 */
fun CreateTaskRequest.toTask(id: Long = 0L): Task {
    return Task.create(
        id = id,
        name = name,
        description = description,
        severity = severity,
        tags = tags,
        groupId = groupId
    )
}

/**
 * Converts a Task entity to a TaskResponse DTO.
 */
fun Task.toResponse(): TaskResponse {
    return TaskResponse(
        id = id,
        name = name,
        description = description,
        severity = severity,
        tags = tags,
        groupId = groupId,
        status = status.name
    )
}

/**
 * Converts a list of Tasks to a list of TaskResponses.
 */
fun List<Task>.toResponseList(): List<TaskResponse> {
    return map { it.toResponse() }
}

/**
 * Parses a status string to TaskStatus enum.
 * Returns TODO as default if parsing fails.
 */
fun String.toTaskStatus(): TaskStatus {
    return try {
        TaskStatus.valueOf(this.uppercase())
    } catch (e: IllegalArgumentException) {
        TaskStatus.TODO
    }
}

