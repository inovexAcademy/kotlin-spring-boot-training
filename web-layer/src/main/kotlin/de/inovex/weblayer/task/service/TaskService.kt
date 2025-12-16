package de.inovex.weblayer.task.service

import de.inovex.weblayer.task.dto.CreateTaskRequest
import de.inovex.weblayer.task.dto.TaskResponse
import de.inovex.weblayer.task.dto.UpdateTaskRequest
import kotlinx.coroutines.flow.Flow

/**
 * EXERCISE 1.5a: Task Service Interface
 * 
 * Service interface for task operations using Kotlin coroutines.
 * 
 * Key concepts:
 * - suspend functions for async operations that return a single value
 * - Flow<T> for async operations that return multiple values (streams)
 * - Nullable return types (?) for operations that may not find a result
 * 
 * This interface is already complete - study it to understand the patterns,
 * then implement InMemoryTaskService.
 */
interface TaskService {
    
    /**
     * Creates a new task.
     * suspend because it's an async operation returning one result.
     */
    suspend fun create(request: CreateTaskRequest): TaskResponse
    
    /**
     * Retrieves all tasks, optionally filtered by group.
     * Returns Flow because it streams multiple results.
     * Default parameter allows calling without groupId.
     */
    fun findAll(groupId: Long? = null): Flow<TaskResponse>
    
    /**
     * Retrieves a task by its ID.
     * Returns null if not found (nullable return type).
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
     * Searches tasks by title, description, or tags.
     */
    fun search(query: String): Flow<TaskResponse>
}
