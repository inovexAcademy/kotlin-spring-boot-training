package de.inovex.servicelayer.task.validation

import de.inovex.servicelayer.task.CreateTaskRequest
import de.inovex.servicelayer.task.TaskSeverity
import de.inovex.servicelayer.task.exception.ValidationException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class TaskValidatorTest {

    @Test
    fun `should validate valid task request`() {
        // Given
        val request = CreateTaskRequest(
            name = "Valid Task Name",
            description = "Valid description",
            severity = TaskSeverity.HIGH,
            tags = setOf("tag1", "tag2"),
            groupId = "work"
        )

        // When & Then - should not throw
        assertDoesNotThrow {
            TaskValidator.validate(request)
        }
    }

    @Test
    fun `should reject blank task name`() {
        // Given
        val request = CreateTaskRequest(
            name = "   ",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            TaskValidator.validate(request)
        }
        assertTrue(exception.message?.contains("cannot be blank") == true)
    }

    @Test
    fun `should reject task name too short`() {
        // Given
        val request = CreateTaskRequest(
            name = "AB",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            TaskValidator.validate(request)
        }
        assertTrue(exception.message?.contains("at least 3 characters") == true)
    }

    @Test
    fun `should reject task name too long`() {
        // Given
        val request = CreateTaskRequest(
            name = "A".repeat(101),
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            TaskValidator.validate(request)
        }
        assertTrue(exception.message?.contains("cannot exceed 100 characters") == true)
    }

    @Test
    fun `should reject description too long`() {
        // Given
        val request = CreateTaskRequest(
            name = "Valid Task Name",
            description = "A".repeat(501),
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            TaskValidator.validate(request)
        }
        assertTrue(exception.message?.contains("cannot exceed 500 characters") == true)
    }

    @Test
    fun `should reject too many tags`() {
        // Given
        val request = CreateTaskRequest(
            name = "Valid Task Name",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = (1..11).map { "tag$it" }.toSet(),
            groupId = null
        )

        // When & Then
        val exception = assertThrows(ValidationException::class.java) {
            TaskValidator.validate(request)
        }
        assertTrue(exception.message?.contains("Maximum 10 tags allowed") == true)
    }

    @Test
    fun `should accept empty description`() {
        // Given
        val request = CreateTaskRequest(
            name = "Valid Task Name",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        // When & Then - should not throw
        assertDoesNotThrow {
            TaskValidator.validate(request)
        }
    }

    @Test
    fun `should accept exactly 10 tags`() {
        // Given
        val request = CreateTaskRequest(
            name = "Valid Task Name",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = (1..10).map { "tag$it" }.toSet(),
            groupId = null
        )

        // When & Then - should not throw
        assertDoesNotThrow {
            TaskValidator.validate(request)
        }
    }
}

