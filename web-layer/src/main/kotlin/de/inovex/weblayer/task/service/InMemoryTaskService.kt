package de.inovex.weblayer.task.service

import de.inovex.weblayer.group.service.GroupService
import de.inovex.weblayer.task.dto.CreateTaskRequest
import de.inovex.weblayer.task.dto.TaskResponse
import de.inovex.weblayer.task.dto.UpdateTaskRequest
import de.inovex.weblayer.task.model.TaskStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * In-memory implementation of TaskService.
 * 
 * This demonstrates:
 * - Kotlin coroutines with suspend functions
 * - Flow for streaming data
 * - Thread-safe concurrent collections
 * - Extension functions and scope functions (let, also, apply)
 * - Data class copy() for immutable updates
 */
@Service
class InMemoryTaskService(
    private val groupService: GroupService
) : TaskService {

    private val tasks = ConcurrentHashMap<Long, TaskData>()
    private val idGenerator = AtomicLong(0)

    /**
     * Internal data class for storing task data.
     */
    private data class TaskData(
        val id: Long,
        val title: String,
        val description: String?,
        val priority: de.inovex.weblayer.task.model.TaskPriority,
        val status: TaskStatus,
        val tags: Set<String>,
        val groupId: Long?,
        val createdAt: Instant,
        val updatedAt: Instant,
        val dueDate: Instant?
    )

    override suspend fun create(request: CreateTaskRequest): TaskResponse {
        // Simulate async operation
        delay(10)
        
        val now = Instant.now()
        val id = idGenerator.incrementAndGet()
        
        val task = TaskData(
            id = id,
            title = request.title,
            description = request.description,
            priority = request.priority,
            status = TaskStatus.TODO,
            tags = request.tags,
            groupId = request.groupId,
            createdAt = now,
            updatedAt = now,
            dueDate = request.dueDate
        )
        
        tasks[id] = task
        return task.toResponse()
    }

    override fun findAll(groupId: Long?): Flow<TaskResponse> {
        return tasks.values
            .sortedByDescending { it.createdAt }
            .asFlow()
            .filter { task -> groupId == null || task.groupId == groupId }
            .map { it.toResponseSync() }
    }

    override suspend fun findById(id: Long): TaskResponse? {
        delay(5)
        return tasks[id]?.toResponse()
    }

    override suspend fun update(id: Long, request: UpdateTaskRequest): TaskResponse? {
        delay(10)
        
        val existing = tasks[id] ?: return null
        val now = Instant.now()
        
        // Demonstrates using copy() for immutable updates with nullable fields
        val updated = existing.copy(
            title = request.title ?: existing.title,
            description = request.description ?: existing.description,
            priority = request.priority ?: existing.priority,
            status = request.status ?: existing.status,
            tags = request.tags ?: existing.tags,
            groupId = request.groupId ?: existing.groupId,
            dueDate = request.dueDate ?: existing.dueDate,
            updatedAt = now
        )
        
        tasks[id] = updated
        return updated.toResponse()
    }

    override suspend fun delete(id: Long): Boolean {
        delay(5)
        return tasks.remove(id) != null
    }

    override fun search(query: String): Flow<TaskResponse> {
        val lowerQuery = query.lowercase()
        return tasks.values
            .filter { task ->
                task.title.lowercase().contains(lowerQuery) ||
                    task.description?.lowercase()?.contains(lowerQuery) == true ||
                    task.tags.any { it.lowercase().contains(lowerQuery) }
            }
            .asFlow()
            .map { it.toResponseSync() }
    }

    /**
     * Suspend extension function to convert internal TaskData to TaskResponse.
     * Looks up group name from GroupService.
     */
    private suspend fun TaskData.toResponse(): TaskResponse {
        val groupName = groupId?.let { gid ->
            groupService.findById(gid)?.name
        }
        
        return TaskResponse(
            id = id,
            title = title,
            description = description,
            priority = priority,
            status = status,
            tags = tags,
            groupId = groupId,
            groupName = groupName,
            createdAt = createdAt,
            updatedAt = updatedAt,
            dueDate = dueDate
        )
    }

    /**
     * Non-suspend version for use in Flow transformations.
     */
    private fun TaskData.toResponseSync(): TaskResponse {
        return TaskResponse(
            id = id,
            title = title,
            description = description,
            priority = priority,
            status = status,
            tags = tags,
            groupId = groupId,
            groupName = null, // Group name lookup skipped in sync version
            createdAt = createdAt,
            updatedAt = updatedAt,
            dueDate = dueDate
        )
    }
}
