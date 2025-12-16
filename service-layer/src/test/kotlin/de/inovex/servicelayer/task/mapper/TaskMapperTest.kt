package de.inovex.servicelayer.task.mapper

import de.inovex.servicelayer.task.CreateTaskRequest
import de.inovex.servicelayer.task.TaskResponse
import de.inovex.servicelayer.task.TaskSeverity
import de.inovex.servicelayer.task.repository.Task
import de.inovex.servicelayer.task.repository.TaskStatus
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class TaskMapperTest {

    @Test
    fun `should convert CreateTaskRequest to Task with default id`() {
        // Given
        val request = CreateTaskRequest(
            name = "Test Task",
            description = "Test Description",
            severity = TaskSeverity.HIGH,
            tags = setOf("test", "important"),
            groupId = "work"
        )

        // When
        val task = request.toTask()

        // Then
        assertEquals(0L, task.id)
        assertEquals("Test Task", task.name)
        assertEquals("Test Description", task.description)
        assertEquals(TaskSeverity.HIGH, task.severity)
        assertEquals(setOf("test", "important"), task.tags)
        assertEquals("work", task.groupId)
        assertEquals(TaskStatus.TODO, task.status)
        assertNotNull(task.createdAt)
        assertNotNull(task.updatedAt)
    }

    @Test
    fun `should convert CreateTaskRequest to Task with custom id`() {
        // Given
        val request = CreateTaskRequest(
            name = "Test Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        // When
        val task = request.toTask(id = 42L)

        // Then
        assertEquals(42L, task.id)
        assertEquals("Test Task", task.name)
        assertNull(task.description)
        assertEquals(TaskSeverity.MEDIUM, task.severity)
        assertTrue(task.tags.isEmpty())
        assertNull(task.groupId)
    }

    @Test
    fun `should convert Task to TaskResponse`() {
        // Given
        val task = Task(
            id = 1L,
            name = "Test Task",
            description = "Test Description",
            severity = TaskSeverity.HIGH,
            tags = setOf("test", "important"),
            groupId = "work",
            status = TaskStatus.IN_PROGRESS,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        // When
        val response = task.toResponse()

        // Then
        assertEquals(1L, response.id)
        assertEquals("Test Task", response.name)
        assertEquals("Test Description", response.description)
        assertEquals(TaskSeverity.HIGH, response.severity)
        assertEquals(setOf("test", "important"), response.tags)
        assertEquals("work", response.groupId)
        assertEquals("IN_PROGRESS", response.status)
    }

    @Test
    fun `should convert Task with null values to TaskResponse`() {
        // Given
        val task = Task(
            id = 2L,
            name = "Minimal Task",
            description = null,
            severity = TaskSeverity.LOW,
            tags = emptySet(),
            groupId = null,
            status = TaskStatus.TODO,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        // When
        val response = task.toResponse()

        // Then
        assertEquals(2L, response.id)
        assertEquals("Minimal Task", response.name)
        assertNull(response.description)
        assertEquals(TaskSeverity.LOW, response.severity)
        assertTrue(response.tags.isEmpty())
        assertNull(response.groupId)
        assertEquals("TODO", response.status)
    }

    @Test
    fun `should convert list of Tasks to list of TaskResponses`() {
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

        // When
        val responses = tasks.toResponseList()

        // Then
        assertEquals(2, responses.size)
        assertEquals(1L, responses[0].id)
        assertEquals("Task 1", responses[0].name)
        assertEquals(2L, responses[1].id)
        assertEquals("Task 2", responses[1].name)
    }

    @Test
    fun `should convert empty list of Tasks to empty list`() {
        // Given
        val tasks = emptyList<Task>()

        // When
        val responses = tasks.toResponseList()

        // Then
        assertTrue(responses.isEmpty())
    }

    @Test
    fun `should parse valid status string to TaskStatus`() {
        // When & Then
        assertEquals(TaskStatus.TODO, "TODO".toTaskStatus())
        assertEquals(TaskStatus.IN_PROGRESS, "IN_PROGRESS".toTaskStatus())
        assertEquals(TaskStatus.DONE, "DONE".toTaskStatus())
        assertEquals(TaskStatus.CANCELLED, "CANCELLED".toTaskStatus())
    }

    @Test
    fun `should parse lowercase status string to TaskStatus`() {
        // When & Then
        assertEquals(TaskStatus.TODO, "todo".toTaskStatus())
        assertEquals(TaskStatus.IN_PROGRESS, "in_progress".toTaskStatus())
        assertEquals(TaskStatus.DONE, "done".toTaskStatus())
    }

    @Test
    fun `should return TODO as default for invalid status string`() {
        // When & Then
        assertEquals(TaskStatus.TODO, "INVALID_STATUS".toTaskStatus())
        assertEquals(TaskStatus.TODO, "".toTaskStatus())
        assertEquals(TaskStatus.TODO, "random".toTaskStatus())
    }

    @Test
    fun `should handle all TaskStatus values in conversion`() {
        // Given
        val statuses = TaskStatus.values()

        // When & Then
        statuses.forEach { status ->
            val task = Task(
                id = 1L,
                name = "Test",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = null,
                status = status,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
            val response = task.toResponse()
            assertEquals(status.name, response.status)
        }
    }
}

