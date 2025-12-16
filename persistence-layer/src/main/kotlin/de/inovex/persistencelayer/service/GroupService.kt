package de.inovex.persistencelayer.service

import de.inovex.persistencelayer.dto.CreateGroupRequest
import de.inovex.persistencelayer.dto.GroupResponse
import de.inovex.persistencelayer.dto.UpdateGroupRequest
import de.inovex.persistencelayer.dto.toEntity
import de.inovex.persistencelayer.dto.toResponse
import de.inovex.persistencelayer.repository.TaskGroupRepository
import de.inovex.persistencelayer.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

/**
 * Service interface for group operations.
 * Uses suspend functions and Flow for coroutine-based async operations.
 */
interface GroupService {
    suspend fun create(request: CreateGroupRequest): GroupResponse
    fun findAll(): Flow<GroupResponse>
    suspend fun findById(id: Long): GroupResponse?
    suspend fun update(id: Long, request: UpdateGroupRequest): GroupResponse?
    suspend fun delete(id: Long): Boolean
}

/**
 * Implementation of GroupService using R2DBC.
 * 
 * Demonstrates:
 * - Kotlin coroutines with Spring Data R2DBC
 * - Fully non-blocking database access
 * - Business logic validation
 */
@Service
@Transactional
class GroupServiceImpl(
    private val taskGroupRepository: TaskGroupRepository,
    private val taskRepository: TaskRepository
) : GroupService {

    override suspend fun create(request: CreateGroupRequest): GroupResponse {
        // Validate unique name
        require(!taskGroupRepository.existsByName(request.name)) {
            "Group with name '${request.name}' already exists"
        }

        val group = request.toEntity()
        val savedGroup = taskGroupRepository.save(group)
        return savedGroup.toResponse(0)
    }

    override fun findAll(): Flow<GroupResponse> {
        return taskGroupRepository.findAllByOrderByNameAsc()
            .map { group ->
                // Note: In a real app, you'd use a more efficient query
                group.toResponse(0)
            }
    }

    override suspend fun findById(id: Long): GroupResponse? {
        val group = taskGroupRepository.findById(id) ?: return null
        val taskCount = taskRepository.countByGroupId(id).toInt()
        return group.toResponse(taskCount)
    }

    override suspend fun update(id: Long, request: UpdateGroupRequest): GroupResponse? {
        val existing = taskGroupRepository.findById(id) ?: return null

        // Validate unique name if changing
        request.name?.let { newName ->
            if (newName != existing.name && taskGroupRepository.existsByName(newName)) {
                throw IllegalArgumentException("Group with name '$newName' already exists")
            }
        }

        val updated = existing.copy(
            name = request.name ?: existing.name,
            description = request.description ?: existing.description,
            color = request.color ?: existing.color,
            updatedAt = Instant.now()
        )

        val savedGroup = taskGroupRepository.save(updated)
        val taskCount = taskRepository.countByGroupId(id).toInt()
        return savedGroup.toResponse(taskCount)
    }

    override suspend fun delete(id: Long): Boolean {
        if (!taskGroupRepository.existsById(id)) {
            return false
        }

        // Delete all tasks in the group first
        taskRepository.deleteAllByGroupId(id)
        taskGroupRepository.deleteById(id)
        return true
    }
}
