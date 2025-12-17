package de.inovex.weblayer.task.service

import de.inovex.weblayer.task.dto.CreateTaskRequest
import de.inovex.weblayer.task.dto.TaskResponse
import de.inovex.weblayer.task.dto.UpdateTaskRequest
import kotlinx.coroutines.flow.Flow

/**
 * Service interface for task operations.
 * Uses suspend functions and Flow for coroutine-based async operations.
 * 
 * This demonstrates:
 * - Kotlin coroutines integration with Spring
 * - Flow for reactive streams
 * - Suspend functions for async operations
 */
interface TaskService {
    
    /**
     * Creates a new task.
     */
    suspend fun create(request: CreateTaskRequest): TaskResponse
    
    /**
     * Retrieves all tasks, optionally filtered by group.
     * Returns a Flow for efficient streaming of results.
     */
    fun findAll(groupId: Long? = null): Flow<TaskResponse>
    
    /**
     * Retrieves a task by its ID.
     * Returns null if not found.
     */
    suspend fun findById(id: Long): TaskResponse?
    
    /**
     * Updates an existing task.
     * Returns the updated task or null if not found.
     */
    suspend fun update(id: Long, request: UpdateTaskRequest): TaskResponse?
    
    /**
     * Deletes a task by its ID.
     * Returns true if deleted, false if not found.
     */
    suspend fun delete(id: Long): Boolean
    
    /**
     * Searches tasks by title or description.
     */
    fun search(query: String): Flow<TaskResponse>
}

