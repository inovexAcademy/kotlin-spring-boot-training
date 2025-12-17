package de.inovex.weblayer.group.service

import de.inovex.weblayer.group.dto.CreateGroupRequest
import de.inovex.weblayer.group.dto.GroupResponse
import de.inovex.weblayer.group.dto.UpdateGroupRequest
import kotlinx.coroutines.flow.Flow

/**
 * Service interface for group operations.
 * Uses suspend functions and Flow for coroutine-based async operations.
 */
interface GroupService {
    
    /**
     * Creates a new group.
     */
    suspend fun create(request: CreateGroupRequest): GroupResponse
    
    /**
     * Retrieves all groups.
     */
    fun findAll(): Flow<GroupResponse>
    
    /**
     * Retrieves a group by its ID.
     */
    suspend fun findById(id: Long): GroupResponse?
    
    /**
     * Updates an existing group.
     */
    suspend fun update(id: Long, request: UpdateGroupRequest): GroupResponse?
    
    /**
     * Deletes a group by its ID.
     */
    suspend fun delete(id: Long): Boolean
}

