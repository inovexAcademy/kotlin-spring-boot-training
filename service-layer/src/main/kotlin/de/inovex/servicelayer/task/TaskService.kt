package de.inovex.servicelayer.task

import de.inovex.servicelayer.task.repository.TaskStatus

interface TaskService {
    fun create(request: CreateTaskRequest): TaskResponse
    fun getAll(groupId: String?): List<TaskResponse>
    fun getById(id: Long): TaskResponse?
    fun delete(id: Long)
    
    /**
     * Creates a task with group validation and orchestration.
     * Demonstrates coordination between multiple repositories within a transaction.
     */
    fun createTaskWithGroup(request: CreateTaskRequest, groupId: String): TaskResponse
    
    /**
     * Updates task status with transaction management.
     * Demonstrates transaction rollback on failure.
     */
    fun updateTaskStatus(taskId: Long, newStatus: TaskStatus): TaskResponse
}

