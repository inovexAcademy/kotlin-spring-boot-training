package de.inovex.servicelayer.task.helper

import de.inovex.servicelayer.task.CreateTaskRequest
import de.inovex.servicelayer.task.TaskResponse
import de.inovex.servicelayer.task.TaskService
import de.inovex.servicelayer.task.TaskSeverity

class TaskServiceImpl: TaskService {
    override fun create(request: CreateTaskRequest): TaskResponse {
        return TaskResponse(
            id = 1L,
            name = request.name,
            description = request.description,
            severity = request.severity,
            tags = request.tags,
            groupId = request.groupId,
            status = "TODO"
        )
    }

    override fun getAll(groupId: String?): List<TaskResponse> {
        return listOf(
            TaskResponse(
                id = 1L,
                name = "Dummy Task 1",
                description = "This is a dummy task",
                severity = TaskSeverity.MEDIUM,
                tags = setOf("dummy", "test"),
                groupId = groupId,
                status = "TODO"
            ),
            TaskResponse(
                id = 2L,
                name = "Dummy Task 2",
                description = "Another dummy task",
                severity = TaskSeverity.HIGH,
                tags = setOf("dummy"),
                groupId = groupId,
                status = "IN_PROGRESS"
            )
        )
    }

    override fun getById(id: Long): TaskResponse? {
        return if (id > 0) {
            TaskResponse(
                id = id,
                name = "Dummy Task $id",
                description = "This is a dummy task with id $id",
                severity = TaskSeverity.MEDIUM,
                tags = setOf("dummy"),
                groupId = null,
                status = "TODO"
            )
        } else {
            null
        }
    }

    override fun delete(id: Long) {
        // Dummy implementation - does nothing
    }
}

