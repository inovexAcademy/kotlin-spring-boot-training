package de.inovex.weblayer.group.service

import de.inovex.weblayer.group.dto.CreateGroupRequest
import de.inovex.weblayer.group.dto.GroupResponse
import de.inovex.weblayer.group.dto.UpdateGroupRequest
import kotlinx.coroutines.flow.Flow

/**
 * Service interface for group operations.
 */
interface GroupService {
    suspend fun create(request: CreateGroupRequest): GroupResponse
    fun findAll(): Flow<GroupResponse>
    suspend fun findById(id: Long): GroupResponse?
    suspend fun update(id: Long, request: UpdateGroupRequest): GroupResponse?
    suspend fun delete(id: Long): Boolean
}
