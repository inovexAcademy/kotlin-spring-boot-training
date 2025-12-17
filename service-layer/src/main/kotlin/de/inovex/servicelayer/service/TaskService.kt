package de.inovex.servicelayer.service

import de.inovex.servicelayer.domain.model.Task
import de.inovex.servicelayer.dto.CreateTaskRequest
import de.inovex.servicelayer.dto.TaskResponse
import de.inovex.servicelayer.dto.UpdateTaskRequest
import de.inovex.servicelayer.dto.toEntity
import de.inovex.servicelayer.dto.toResponse
import de.inovex.servicelayer.repository.TaskGroupRepository
import de.inovex.servicelayer.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

/**
 * Service interface for task operations.
 */
interface TaskService {
    suspend fun create(request: CreateTaskRequest): TaskResponse
    fun findAll(groupId: Long? = null): Flow<TaskResponse>
    suspend fun findById(id: Long): TaskResponse?
    suspend fun update(id: Long, request: UpdateTaskRequest): TaskResponse?
    suspend fun delete(id: Long): Boolean
    fun search(query: String): Flow<TaskResponse>
}

/**
 * Implementation of TaskService.
 * 
 * Demonstrates:
 * - Kotlin coroutines with Spring Data R2DBC
 * - Transactional operations with @Transactional
 * - Extension functions for DTO mapping
 * - Flow transformations
 */
@Service
@Transactional
class TaskServiceImpl(
    private val taskRepository: TaskRepository,
    private val taskGroupRepository: TaskGroupRepository
) : TaskService {

    override suspend fun create(request: CreateTaskRequest): TaskResponse {
        // Validate group exists if provided
        request.groupId?.let { groupId ->
            require(taskGroupRepository.existsById(groupId)) {
                "Group with id $groupId not found"
            }
        }

        val task = request.toEntity()
        val savedTask = taskRepository.save(task)
        return savedTask.toResponseWithGroup()
    }

    override fun findAll(groupId: Long?): Flow<TaskResponse> {
        val tasks = if (groupId != null) {
            taskRepository.findByGroupId(groupId)
        } else {
            taskRepository.findAllByOrderByCreatedAtDesc()
        }
        return tasks.map { it.toResponseWithGroupSync() }
    }

    override suspend fun findById(id: Long): TaskResponse? {
        return taskRepository.findById(id)?.toResponseWithGroup()
    }

    override suspend fun update(id: Long, request: UpdateTaskRequest): TaskResponse? {
        val existing = taskRepository.findById(id) ?: return null

        // Validate group exists if provided
        request.groupId?.let { groupId ->
            require(taskGroupRepository.existsById(groupId)) {
                "Group with id $groupId not found"
            }
        }

        val updated = existing.copy(
            title = request.title ?: existing.title,
            description = request.description ?: existing.description,
            priority = request.priority ?: existing.priority,
            status = request.status ?: existing.status,
            tags = request.tags?.let { Task.tagsToString(it) } ?: existing.tags,
            groupId = request.groupId ?: existing.groupId,
            dueDate = request.dueDate ?: existing.dueDate,
            updatedAt = Instant.now()
        )

        val savedTask = taskRepository.save(updated)
        return savedTask.toResponseWithGroup()
    }

    override suspend fun delete(id: Long): Boolean {
        return if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id)
            true
        } else {
            false
        }
    }

    override fun search(query: String): Flow<TaskResponse> {
        return taskRepository.searchByTitleOrDescription(query)
            .map { it.toResponseWithGroupSync() }
    }

    /**
     * Suspend extension function to convert Task to TaskResponse with group name lookup.
     */
    private suspend fun Task.toResponseWithGroup(): TaskResponse {
        val groupName = groupId?.let { gid ->
            taskGroupRepository.findById(gid)?.name
        }
        return toResponse(groupName)
    }

    /**
     * Non-suspend version for use in Flow transformations.
     * Group name is not resolved to avoid blocking in the flow.
     */
    private fun Task.toResponseWithGroupSync(): TaskResponse {
        return toResponse(null)
    }
}

