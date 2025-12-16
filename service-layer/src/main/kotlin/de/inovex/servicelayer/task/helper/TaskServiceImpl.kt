package de.inovex.servicelayer.task.helper

import de.inovex.servicelayer.task.CreateTaskRequest
import de.inovex.servicelayer.task.TaskResponse
import de.inovex.servicelayer.task.TaskService
import de.inovex.servicelayer.task.mapper.toResponse
import de.inovex.servicelayer.task.mapper.toResponseList
import de.inovex.servicelayer.task.mapper.toTask
import de.inovex.servicelayer.task.repository.TaskRepository
import org.springframework.stereotype.Service

/**
 * Service implementation for Task operations.
 * Follows Kotlin best practices:
 * - Uses extension functions for mapping
 * - Uses scope functions (let, apply)
 * - Proper null safety
 * - Clean separation of concerns
 */
class TaskServiceImpl(
    private val taskRepository: TaskRepository
) : TaskService {

    override fun create(request: CreateTaskRequest): TaskResponse {
        val task = request.toTask()
        return taskRepository.save(task)
            .toResponse()
    }

    override fun getAll(groupId: String?): List<TaskResponse> {
        return taskRepository.findAll(groupId)
            .toResponseList()
    }

    override fun getById(id: Long): TaskResponse? {
        return taskRepository.findById(id)
            ?.toResponse()
    }

    override fun delete(id: Long) {
        taskRepository.deleteById(id)
    }
}

