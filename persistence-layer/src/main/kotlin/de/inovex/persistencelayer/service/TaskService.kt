package de.inovex.persistencelayer.service

import de.inovex.persistencelayer.dto.CreateTaskRequest
import de.inovex.persistencelayer.dto.TaskResponse
import de.inovex.persistencelayer.dto.UpdateTaskRequest
import de.inovex.persistencelayer.dto.toEntity
import de.inovex.persistencelayer.dto.toResponse
import de.inovex.persistencelayer.entity.TaskEntity
import de.inovex.persistencelayer.entity.TaskStatus
import de.inovex.persistencelayer.repository.TaskGroupRepository
import de.inovex.persistencelayer.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.dao.OptimisticLockingFailureException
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
    
    // Batch operations (Exercise 3.3)
    suspend fun updateStatusBatch(ids: List<Long>, status: TaskStatus): Int
    suspend fun deleteByGroup(groupId: Long): Int
    
    // Advanced queries (Exercise 3.2)
    fun findOverdue(): Flow<TaskResponse>
    fun findByPriorityPaginated(priority: String, page: Int, size: Int): Flow<TaskResponse>
}

/**
 * Task Service Implementation.
 * 
 * This is a COMPLETE working implementation for reference.
 * Study how it uses the repository methods and handles transactions.
 * 
 * Key patterns demonstrated:
 * - Repository method calls with suspend and Flow
 * - Extension functions for DTO mapping
 * - Optimistic locking error handling (Exercise 3.4b)
 * - Batch operations using custom queries
 */
@Service
@Transactional
class TaskServiceImpl(
    private val taskRepository: TaskRepository,
    private val taskGroupRepository: TaskGroupRepository
) : TaskService {

    override suspend fun create(request: CreateTaskRequest): TaskResponse {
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
        return tasks.map { it.toResponseSync() }
    }

    override suspend fun findById(id: Long): TaskResponse? {
        return taskRepository.findById(id)?.toResponseWithGroup()
    }

    /**
     * Update with optimistic locking.
     * 
     * EXERCISE 3.4b: Handling OptimisticLockingFailureException
     * 
     * When two concurrent updates happen, one will fail with
     * OptimisticLockingFailureException because the version doesn't match.
     * 
     * In a real application, you might:
     * - Retry the operation
     * - Return a conflict error to the client
     * - Merge the changes
     */
    override suspend fun update(id: Long, request: UpdateTaskRequest): TaskResponse? {
        val existing = taskRepository.findById(id) ?: return null

        request.groupId?.let { groupId ->
            require(taskGroupRepository.existsById(groupId)) {
                "Group with id $groupId not found"
            }
        }

        val updated = existing.copy(
            title = request.title ?: existing.title,
            description = request.description ?: existing.description,
            priority = request.priority?.name ?: existing.priority,
            status = request.status?.name ?: existing.status,
            tags = request.tags?.let { TaskEntity.tagsToString(it) } ?: existing.tags,
            groupId = request.groupId ?: existing.groupId,
            dueDate = request.dueDate ?: existing.dueDate,
            updatedAt = Instant.now()
            // Note: version field is NOT copied - Spring manages it automatically
        )

        return try {
            val savedTask = taskRepository.save(updated)
            savedTask.toResponseWithGroup()
        } catch (e: OptimisticLockingFailureException) {
            // In a real app, you might retry or return a specific error
            throw IllegalStateException("Task was modified by another user. Please refresh and try again.", e)
        }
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
            .map { it.toResponseSync() }
    }

    // =========================================================================
    // Batch Operations (Exercise 3.3 demonstration)
    // =========================================================================

    override suspend fun updateStatusBatch(ids: List<Long>, status: TaskStatus): Int {
        if (ids.isEmpty()) return 0
        return taskRepository.updateStatusForIds(ids, status.name)
    }

    override suspend fun deleteByGroup(groupId: Long): Int {
        return taskRepository.deleteAllByGroupId(groupId)
    }

    // =========================================================================
    // Advanced Queries (Exercise 3.2 demonstration)
    // =========================================================================

    override fun findOverdue(): Flow<TaskResponse> {
        return taskRepository.findOverdueTasks(Instant.now())
            .map { it.toResponseSync() }
    }

    override fun findByPriorityPaginated(priority: String, page: Int, size: Int): Flow<TaskResponse> {
        val offset = page * size
        return taskRepository.findByPriorityWithPagination(priority, size, offset)
            .map { it.toResponseSync() }
    }

    // =========================================================================
    // Helper extension functions
    // =========================================================================

    private suspend fun TaskEntity.toResponseWithGroup(): TaskResponse {
        val groupName = groupId?.let { gid ->
            taskGroupRepository.findById(gid)?.name
        }
        return toResponse(groupName)
    }

    private fun TaskEntity.toResponseSync(): TaskResponse {
        return toResponse(null)
    }
}
