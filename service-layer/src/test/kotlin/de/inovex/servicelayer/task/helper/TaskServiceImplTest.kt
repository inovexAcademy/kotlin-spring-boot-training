package de.inovex.servicelayer.task.helper

import de.inovex.servicelayer.task.CreateTaskRequest
import de.inovex.servicelayer.task.TaskResponse
import de.inovex.servicelayer.task.TaskSeverity
import de.inovex.servicelayer.task.repository.Task
import de.inovex.servicelayer.task.repository.TaskRepository
import de.inovex.servicelayer.task.repository.TaskStatus
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class TaskServiceImplTest {

    private lateinit var taskRepository: TaskRepository
    private lateinit var taskService: TaskServiceImpl

    @BeforeEach
    fun setUp() {
        taskRepository = mockk()
        taskService = TaskServiceImpl(taskRepository)
    }

    @Test
    fun `should create task successfully`() {
        // Given
        val createRequest = CreateTaskRequest(
            name = "Test Task",
            description = "Test Description",
            severity = TaskSeverity.HIGH,
            tags = setOf("test", "important"),
            groupId = "work"
        )
        val savedTask = Task(
            id = 1L,
            name = "Test Task",
            description = "Test Description",
            severity = TaskSeverity.HIGH,
            tags = setOf("test", "important"),
            groupId = "work",
            status = TaskStatus.TODO,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        every { taskRepository.save(any()) } returns savedTask

        // When
        val result = taskService.create(createRequest)

        // Then
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("Test Task", result.name)
        assertEquals("Test Description", result.description)
        assertEquals(TaskSeverity.HIGH, result.severity)
        assertEquals(setOf("test", "important"), result.tags)
        assertEquals("work", result.groupId)
        assertEquals("TODO", result.status)

        verify(exactly = 1) { taskRepository.save(any()) }
    }

    @Test
    fun `should get all tasks when groupId is null`() {
        // Given
        val tasks = listOf(
            Task(
                id = 1L,
                name = "Task 1",
                description = "Description 1",
                severity = TaskSeverity.MEDIUM,
                tags = setOf("tag1"),
                groupId = "work",
                status = TaskStatus.TODO,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            ),
            Task(
                id = 2L,
                name = "Task 2",
                description = "Description 2",
                severity = TaskSeverity.HIGH,
                tags = setOf("tag2"),
                groupId = "personal",
                status = TaskStatus.IN_PROGRESS,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
        )

        every { taskRepository.findAll(null) } returns tasks

        // When
        val result = taskService.getAll(null)

        // Then
        assertEquals(2, result.size)
        assertEquals(1L, result[0].id)
        assertEquals("Task 1", result[0].name)
        assertEquals(2L, result[1].id)
        assertEquals("Task 2", result[1].name)

        verify(exactly = 1) { taskRepository.findAll(null) }
    }

    @Test
    fun `should get tasks filtered by groupId`() {
        // Given
        val groupId = "work"
        val tasks = listOf(
            Task(
                id = 1L,
                name = "Task 1",
                description = "Description 1",
                severity = TaskSeverity.MEDIUM,
                tags = setOf("tag1"),
                groupId = groupId,
                status = TaskStatus.TODO,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
        )

        every { taskRepository.findAll(groupId) } returns tasks

        // When
        val result = taskService.getAll(groupId)

        // Then
        assertEquals(1, result.size)
        assertEquals(groupId, result[0].groupId)
        assertEquals("Task 1", result[0].name)

        verify(exactly = 1) { taskRepository.findAll(groupId) }
    }

    @Test
    fun `should return empty list when no tasks found`() {
        // Given
        every { taskRepository.findAll(null) } returns emptyList()

        // When
        val result = taskService.getAll(null)

        // Then
        assertTrue(result.isEmpty())

        verify(exactly = 1) { taskRepository.findAll(null) }
    }

    @Test
    fun `should get task by id when task exists`() {
        // Given
        val taskId = 1L
        val task = Task(
            id = taskId,
            name = "Task 1",
            description = "Description 1",
            severity = TaskSeverity.MEDIUM,
            tags = setOf("tag1"),
            groupId = "work",
            status = TaskStatus.TODO,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        every { taskRepository.findById(taskId) } returns task

        // When
        val result = taskService.getById(taskId)

        // Then
        assertNotNull(result)
        assertEquals(taskId, result?.id)
        assertEquals("Task 1", result?.name)

        verify(exactly = 1) { taskRepository.findById(taskId) }
    }

    @Test
    fun `should return null when task does not exist`() {
        // Given
        val taskId = 999L
        every { taskRepository.findById(taskId) } returns null

        // When
        val result = taskService.getById(taskId)

        // Then
        assertNull(result)

        verify(exactly = 1) { taskRepository.findById(taskId) }
    }

    @Test
    fun `should delete task successfully`() {
        // Given
        val taskId = 1L
        every { taskRepository.deleteById(taskId) } returns true

        // When
        taskService.delete(taskId)

        // Then
        verify(exactly = 1) { taskRepository.deleteById(taskId) }
    }

    @Test
    fun `should handle delete when task does not exist`() {
        // Given
        val taskId = 999L
        every { taskRepository.deleteById(taskId) } returns false

        // When
        taskService.delete(taskId)

        // Then
        verify(exactly = 1) { taskRepository.deleteById(taskId) }
    }
}

