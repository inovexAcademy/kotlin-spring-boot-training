package de.inovex.servicelayer.task

import de.inovex.servicelayer.task.exception.TaskGroupNotFoundException
import de.inovex.servicelayer.task.exception.ValidationException
import de.inovex.servicelayer.task.repository.TaskGroupRepository
import de.inovex.servicelayer.task.repository.TaskRepository
import io.mockk.every
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class TaskServiceOrchestrationTest {

    private lateinit var taskRepository: TaskRepository
    private lateinit var taskGroupRepository: TaskGroupRepository
    private lateinit var taskService: TaskService

    @BeforeEach
    fun setUp() {
        taskRepository = io.mockk.mockk()
        taskGroupRepository = io.mockk.mockk()
        taskService = TaskServiceImpl(taskRepository, taskGroupRepository)
    }

    @Test
    fun `should create task with group and update group count`() {
        // Given
        val groupId = "work"
        val group = de.inovex.servicelayer.task.repository.TaskGroup(
            id = groupId,
            name = "Work",
            taskCount = 5L
        )
        val request = CreateTaskRequest(
            name = "New Task",
            description = "Task description",
            severity = TaskSeverity.HIGH,
            tags = setOf("important"),
            groupId = null
        )
        val savedTask = de.inovex.servicelayer.task.repository.Task.create(
            id = 1L,
            name = request.name,
            description = request.description,
            severity = request.severity,
            tags = request.tags,
            groupId = groupId
        )

        every { taskGroupRepository.findById(groupId) } returns group
        every { taskRepository.save(any()) } returns savedTask
        every { taskGroupRepository.save(any()) } returns group

        // When
        val result = taskService.createTaskWithGroup(request, groupId)

        // Then
        assertEquals(1L, result.id)
        assertEquals("New Task", result.name)
        assertEquals(groupId, result.groupId)
        
        // Verify orchestration: group was retrieved, task was saved, group was updated
        verify(exactly = 1) { taskGroupRepository.findById(groupId) }
        verify(exactly = 1) { taskRepository.save(any()) }
        verify(exactly = 1) { taskGroupRepository.save(group) }
        
        // Verify group count was incremented
        assertEquals(6L, group.taskCount)
    }

    @Test
    fun `should throw exception when group does not exist`() {
        // Given
        val groupId = "nonexistent"
        val request = CreateTaskRequest(
            name = "New Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        every { taskGroupRepository.findById(groupId) } returns null

        // When & Then
        val exception = assertThrows(TaskGroupNotFoundException::class.java) {
            taskService.createTaskWithGroup(request, groupId)
        }
        assertEquals("Task group with id 'nonexistent' not found", exception.message)
        
        // Verify task was not created
        verify(exactly = 0) { taskRepository.save(any()) }
    }

    @Test
    fun `should validate request before creating task with group`() {
        // Given
        val groupId = "work"
        val group = de.inovex.servicelayer.task.repository.TaskGroup(
            id = groupId,
            name = "Work",
            taskCount = 0L
        )
        val invalidRequest = CreateTaskRequest(
            name = "AB", // Too short
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        every { taskGroupRepository.findById(groupId) } returns group

        // When & Then
        assertThrows(ValidationException::class.java) {
            taskService.createTaskWithGroup(invalidRequest, groupId)
        }
        
        // Verify task was not created due to validation failure
        verify(exactly = 0) { taskRepository.save(any()) }
        verify(exactly = 0) { taskGroupRepository.save(any()) }
    }

    @Test
    fun `should update task status successfully`() {
        // Given
        val taskId = 1L
        val existingTask = de.inovex.servicelayer.task.repository.Task.create(
            id = taskId,
            name = "Test Task",
            description = "Description",
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )
        val updatedTask = existingTask.copy(
            status = de.inovex.servicelayer.task.repository.TaskStatus.IN_PROGRESS
        )

        every { taskRepository.findById(taskId) } returns existingTask
        every { taskRepository.save(any()) } returns updatedTask

        // When
        val result = taskService.updateTaskStatus(taskId, de.inovex.servicelayer.task.repository.TaskStatus.IN_PROGRESS)

        // Then
        assertEquals("IN_PROGRESS", result.status)
        verify(exactly = 1) { taskRepository.findById(taskId) }
        verify(exactly = 1) { taskRepository.save(any()) }
    }

    @Test
    fun `should throw exception when updating non-existent task status`() {
        // Given
        val taskId = 999L

        every { taskRepository.findById(taskId) } returns null

        // When & Then
        val exception = assertThrows(IllegalArgumentException::class.java) {
            taskService.updateTaskStatus(taskId, de.inovex.servicelayer.task.repository.TaskStatus.DONE)
        }
        assertTrue(exception.message?.contains("not found") == true)
        
        verify(exactly = 0) { taskRepository.save(any()) }
    }

    @Test
    fun `should reject status transition from DONE to other status`() {
        // Given
        val taskId = 1L
        val doneTask = de.inovex.servicelayer.task.repository.Task.create(
            id = taskId,
            name = "Done Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        ).copy(status = de.inovex.servicelayer.task.repository.TaskStatus.DONE)

        every { taskRepository.findById(taskId) } returns doneTask

        // When & Then
        val exception = assertThrows(IllegalArgumentException::class.java) {
            taskService.updateTaskStatus(taskId, de.inovex.servicelayer.task.repository.TaskStatus.IN_PROGRESS)
        }
        assertTrue(exception.message?.contains("Cannot change status") == true)
        assertTrue(exception.message?.contains("DONE") == true)
        
        verify(exactly = 0) { taskRepository.save(any()) }
    }

    @Test
    fun `should reject status transition from CANCELLED to other status`() {
        // Given
        val taskId = 1L
        val cancelledTask = de.inovex.servicelayer.task.repository.Task.create(
            id = taskId,
            name = "Cancelled Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        ).copy(status = de.inovex.servicelayer.task.repository.TaskStatus.CANCELLED)

        every { taskRepository.findById(taskId) } returns cancelledTask

        // When & Then
        val exception = assertThrows(IllegalArgumentException::class.java) {
            taskService.updateTaskStatus(taskId, de.inovex.servicelayer.task.repository.TaskStatus.IN_PROGRESS)
        }
        assertTrue(exception.message?.contains("Cannot change status") == true)
        assertTrue(exception.message?.contains("CANCELLED") == true)
        
        verify(exactly = 0) { taskRepository.save(any()) }
    }

    @Test
    fun `should allow status transition to same status for DONE task`() {
        // Given
        val taskId = 1L
        val doneTask = de.inovex.servicelayer.task.repository.Task.create(
            id = taskId,
            name = "Done Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        ).copy(status = de.inovex.servicelayer.task.repository.TaskStatus.DONE)

        every { taskRepository.findById(taskId) } returns doneTask
        every { taskRepository.save(any()) } returns doneTask

        // When
        val result = taskService.updateTaskStatus(taskId, de.inovex.servicelayer.task.repository.TaskStatus.DONE)

        // Then - should succeed (no change)
        assertEquals("DONE", result.status)
        verify(exactly = 1) { taskRepository.save(any()) }
    }
}

