package de.inovex.servicelayer.task

import de.inovex.servicelayer.task.exception.TaskGroupNotFoundException
import de.inovex.servicelayer.task.mapper.toResponse
import de.inovex.servicelayer.task.mapper.toResponseList
import de.inovex.servicelayer.task.mapper.toTask
import de.inovex.servicelayer.task.repository.TaskRepository
import de.inovex.servicelayer.task.repository.TaskGroupRepository
import de.inovex.servicelayer.task.repository.TaskStatus
import de.inovex.servicelayer.task.validation.TaskValidator
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

/**
 * Service implementation for Task operations.
 * Demonstrates core service layer responsibilities:
 * - Business Logic Encapsulation (validation)
 * - Transaction Management (@Transactional)
 * - Orchestration (coordination of multiple repositories)
 * - Data Transformation (via mapper functions)
 */
open class TaskServiceImpl(
    private val taskRepository: TaskRepository,
    private val taskGroupRepository: TaskGroupRepository
) : TaskService {

    /**
     * Creates a new task with validation.
     * Demonstrates business logic encapsulation through validation.
     */
    @Transactional
    override fun create(request: CreateTaskRequest): TaskResponse {
        // Business Logic: Validate request
        TaskValidator.validate(request)
        
        // Data Transformation: Convert DTO to domain entity
        val task = request.toTask()
        
        // Persistence: Save task
        val savedTask = taskRepository.save(task)
        
        // Data Transformation: Convert domain entity to DTO
        return savedTask.toResponse()
    }

    override fun getAll(groupId: String?): List<TaskResponse> {
        return taskRepository.findAll(groupId)
            .toResponseList()
    }

    override fun getById(id: Long): TaskResponse? {
        return taskRepository.findById(id)
            ?.toResponse()
    }

    /**
     * Deletes a task.
     * Demonstrates transaction management.
     */
    @Transactional
    override fun delete(id: Long) {
        taskRepository.deleteById(id)
    }

    /**
     * Creates a task with group validation and orchestration.
     * Demonstrates orchestration of multiple repositories within a transaction.
     * 
     * Steps:
     * 1. Validate task group exists (TaskGroupRepository)
     * 2. Validate task request (TaskValidator)
     * 3. Create the task (TaskRepository)
     * 4. Update group task count (TaskGroupRepository)
     * 
     * All steps are within a single transaction - if any step fails, all changes roll back.
     */
    @Transactional
    override fun createTaskWithGroup(request: CreateTaskRequest, groupId: String): TaskResponse {
        // Orchestration Step 1: Validate group exists
        val group = taskGroupRepository.findById(groupId)
            ?: throw TaskGroupNotFoundException(groupId)
        
        // Business Logic: Validate task request
        TaskValidator.validate(request)
        
        // Orchestration Step 2: Create task with group ID
        val task = request.toTask().copy(groupId = groupId)
        val savedTask = taskRepository.save(task)
        
        // Orchestration Step 3: Update group task count
        group.incrementTaskCount()
        taskGroupRepository.save(group)
        
        return savedTask.toResponse()
    }

    /**
     * Updates task status with transaction management.
     * Demonstrates transaction rollback on failure.
     * 
     * Example: If task doesn't exist, the transaction ensures no partial updates occur.
     */
    @Transactional
    override fun updateTaskStatus(taskId: Long, newStatus: TaskStatus): TaskResponse {
        // Business Logic: Validate status transition (simplified - could add state machine)
        val task = taskRepository.findById(taskId)
            ?: throw IllegalArgumentException("Task with id $taskId not found")
        
        // Business Logic: Validate status transition rules
        validateStatusTransition(task.status, newStatus)
        
        // Update task status
        val updatedTask = task.copy(
            status = newStatus,
            updatedAt = LocalDateTime.now()
        )
        
        val savedTask = taskRepository.save(updatedTask)
        return savedTask.toResponse()
    }

    /**
     * Helper method to validate status transitions.
     * Demonstrates business rule enforcement.
     */
    private fun validateStatusTransition(currentStatus: TaskStatus, newStatus: TaskStatus) {
        // Business Rule: Cannot transition from DONE or CANCELLED to other states
        if (currentStatus == TaskStatus.DONE || currentStatus == TaskStatus.CANCELLED) {
            if (newStatus != currentStatus) {
                throw IllegalArgumentException(
                    "Cannot change status from $currentStatus to $newStatus. " +
                    "Completed or cancelled tasks cannot be modified."
                )
            }
        }
    }
}
