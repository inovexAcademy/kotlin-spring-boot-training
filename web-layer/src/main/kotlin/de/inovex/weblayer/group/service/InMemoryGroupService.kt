package de.inovex.weblayer.group.service

import de.inovex.weblayer.group.dto.CreateGroupRequest
import de.inovex.weblayer.group.dto.GroupResponse
import de.inovex.weblayer.group.dto.UpdateGroupRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * In-memory implementation of GroupService.
 * 
 * Demonstrates:
 * - Kotlin coroutines with suspend functions
 * - Flow for reactive streams
 * - Data class copy() for immutable updates
 */
@Service
class InMemoryGroupService : GroupService {

    private val groups = ConcurrentHashMap<Long, GroupData>()
    private val idGenerator = AtomicLong(0)

    /**
     * Internal data class for storing group data.
     */
    private data class GroupData(
        val id: Long,
        val name: String,
        val description: String?,
        val color: String?,
        val createdAt: Instant,
        val updatedAt: Instant
    )

    init {
        // Add some sample groups
        runBlocking {
            create(CreateGroupRequest("Work", "Work-related tasks", "#3B82F6"))
            create(CreateGroupRequest("Personal", "Personal tasks", "#10B981"))
            create(CreateGroupRequest("Shopping", "Shopping lists", "#F59E0B"))
        }
    }

    private fun runBlocking(block: suspend () -> Unit) {
        kotlinx.coroutines.runBlocking { block() }
    }

    override suspend fun create(request: CreateGroupRequest): GroupResponse {
        delay(10)
        
        val now = Instant.now()
        val id = idGenerator.incrementAndGet()
        
        val group = GroupData(
            id = id,
            name = request.name,
            description = request.description,
            color = request.color,
            createdAt = now,
            updatedAt = now
        )
        
        groups[id] = group
        return group.toResponse()
    }

    override fun findAll(): Flow<GroupResponse> {
        return groups.values
            .sortedBy { it.name }
            .asFlow()
            .map { it.toResponse() }
    }

    override suspend fun findById(id: Long): GroupResponse? {
        delay(5)
        return groups[id]?.toResponse()
    }

    override suspend fun update(id: Long, request: UpdateGroupRequest): GroupResponse? {
        delay(10)
        
        val existing = groups[id] ?: return null
        val now = Instant.now()
        
        val updated = existing.copy(
            name = request.name ?: existing.name,
            description = request.description ?: existing.description,
            color = request.color ?: existing.color,
            updatedAt = now
        )
        
        groups[id] = updated
        return updated.toResponse()
    }

    override suspend fun delete(id: Long): Boolean {
        delay(5)
        return groups.remove(id) != null
    }

    /**
     * Extension function to convert GroupData to GroupResponse.
     */
    private fun GroupData.toResponse(): GroupResponse {
        return GroupResponse(
            id = id,
            name = name,
            description = description,
            color = color,
            taskCount = 0, // Would be calculated from task service in real implementation
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}

