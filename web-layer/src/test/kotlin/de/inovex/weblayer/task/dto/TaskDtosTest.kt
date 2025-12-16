package de.inovex.weblayer.task.dto

import de.inovex.weblayer.task.model.TaskPriority
import de.inovex.weblayer.task.model.TaskStatus
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Unit tests for Exercise 1.2: Task DTOs
 * 
 * Run with: ./gradlew test --tests "*TaskDtosTest*"
 * 
 * Note: These tests require Exercise 1.1 (enums) to be completed first.
 */
class TaskDtosTest {

    // Helper to get enum values (works with both PLACEHOLDER and real values)
    private fun getMediumPriority(): TaskPriority = 
        TaskPriority.entries.find { it.name == "MEDIUM" } ?: TaskPriority.entries.first()
    
    private fun getTodoStatus(): TaskStatus = 
        TaskStatus.entries.find { it.name == "TODO" } ?: TaskStatus.entries.first()
    
    private fun getDoneStatus(): TaskStatus = 
        TaskStatus.entries.find { it.name == "DONE" } ?: TaskStatus.entries.first()

    // ========== Exercise 1.2a: CreateTaskRequest ==========

    @Test
    fun `CreateTaskRequest should have required title`() {
        val request = CreateTaskRequest(title = "Test Task")
        assertEquals("Test Task", request.title)
    }

    @Test
    fun `CreateTaskRequest should have default null description`() {
        val request = CreateTaskRequest(title = "Test")
        assertEquals(null, request.description)
    }

    @Test
    fun `CreateTaskRequest should have default empty tags`() {
        val request = CreateTaskRequest(title = "Test")
        assertTrue(request.tags.isEmpty())
    }

    @Test
    fun `CreateTaskRequest should allow custom values`() {
        val request = CreateTaskRequest(
            title = "Custom Task",
            description = "A description",
            tags = setOf("tag1", "tag2"),
            groupId = 42L
        )
        assertEquals("Custom Task", request.title)
        assertEquals("A description", request.description)
        assertEquals(setOf("tag1", "tag2"), request.tags)
        assertEquals(42L, request.groupId)
    }

    // ========== Exercise 1.2b: UpdateTaskRequest ==========

    @Test
    fun `UpdateTaskRequest should have all nullable fields`() {
        val request = UpdateTaskRequest()
        assertEquals(null, request.title)
        assertEquals(null, request.description)
        assertEquals(null, request.priority)
        assertEquals(null, request.status)
        assertEquals(null, request.tags)
        assertEquals(null, request.groupId)
        assertEquals(null, request.dueDate)
    }

    @Test
    fun `UpdateTaskRequest should allow partial updates`() {
        val request = UpdateTaskRequest(title = "New Title", priority = getMediumPriority())
        assertEquals("New Title", request.title)
        assertEquals(null, request.description) // Not updated
        assertEquals(getMediumPriority(), request.priority)
    }

    // ========== Exercise 1.2c: TaskResponse computed properties ==========

    private fun createTestResponse(
        status: TaskStatus = getTodoStatus(),
        dueDate: Instant? = null
    ): TaskResponse {
        return TaskResponse(
            id = 1L,
            title = "Test Task",
            description = null,
            priority = getMediumPriority(),
            status = status,
            tags = emptySet(),
            groupId = null,
            groupName = null,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
            dueDate = dueDate
        )
    }

    @Test
    fun `isOverdue should return false when dueDate is null`() {
        val response = createTestResponse(dueDate = null)
        assertFalse(response.isOverdue)
    }

    @Test
    fun `isOverdue should return false when dueDate is in the future`() {
        val futureDate = Instant.now().plus(1, ChronoUnit.DAYS)
        val response = createTestResponse(dueDate = futureDate)
        assertFalse(response.isOverdue)
    }

    @Test
    fun `isOverdue should return true when dueDate is past and status is not terminal`() {
        val pastDate = Instant.now().minus(1, ChronoUnit.DAYS)
        val todoStatus = TaskStatus.entries.find { it.name == "TODO" && !it.isTerminal }
        if (todoStatus != null) {
            val response = createTestResponse(status = todoStatus, dueDate = pastDate)
            assertTrue(response.isOverdue)
        }
    }

    @Test
    fun `isOverdue should return false when status is terminal even if past due`() {
        val pastDate = Instant.now().minus(1, ChronoUnit.DAYS)
        val doneStatus = TaskStatus.entries.find { it.name == "DONE" && it.isTerminal }
        if (doneStatus != null) {
            val response = createTestResponse(status = doneStatus, dueDate = pastDate)
            assertFalse(response.isOverdue)
        }
    }

    @Test
    fun `isCompleted should return true when status is DONE`() {
        val doneStatus = TaskStatus.entries.find { it.name == "DONE" }
        if (doneStatus != null) {
            val response = createTestResponse(status = doneStatus)
            assertTrue(response.isCompleted)
        }
    }

    @Test
    fun `isCompleted should return false when status is not DONE`() {
        val todoStatus = TaskStatus.entries.find { it.name == "TODO" }
        if (todoStatus != null) {
            val response = createTestResponse(status = todoStatus)
            assertFalse(response.isCompleted)
        }
    }
}

