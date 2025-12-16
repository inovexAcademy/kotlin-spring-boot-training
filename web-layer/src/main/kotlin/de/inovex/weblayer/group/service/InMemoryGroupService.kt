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
 * REFERENCE IMPLEMENTATION: In-Memory Group Service
 * 
 * This is a complete implementation for reference.
 * Study how it uses ConcurrentHashMap, AtomicLong, and Flow.
 */
@Service
class InMemoryGroupService : GroupService {

    private val groups = ConcurrentHashMap<Long, GroupData>()
    private val idGenerator = AtomicLong(0)

    private data class GroupData(
        val id: Long,
        val name: String,
        val description: String?,
        val color: String?,
        val createdAt: Instant,
        val updatedAt: Instant
    )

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
            .sortedByDescending { it.createdAt }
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

    private fun GroupData.toResponse(): GroupResponse {
        return GroupResponse(
            id = id,
            name = name,
            description = description,
            color = color,
            taskCount = 0,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}
