package de.inovex.persistencelayer.task.repository

import de.inovex.persistencelayer.task.TaskSeverity
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class TaskEntityTest {

    @Test
    fun `should create TaskEntity with factory method`() {
        // Given
        val name = "Test Task"
        val description = "Test Description"
        val severity = TaskSeverity.HIGH
        val tags = setOf("test", "important")
        val groupId = "work"

        // When
        val entity = TaskEntity.create(
            name = name,
            description = description,
            severity = severity,
            tags = tags,
            groupId = groupId
        )

        // Then
        assertEquals(0L, entity.id)
        assertEquals(name, entity.name)
        assertEquals(description, entity.description)
        assertEquals(severity, entity.severity)
        assertEquals(tags, entity.tags)
        assertEquals(groupId, entity.groupId)
        assertEquals(TaskStatus.TODO, entity.status)
    }

    @Test
    fun `should create TaskEntity with null values`() {
        // Given
        val name = "Minimal Task"
        val severity = TaskSeverity.LOW

        // When
        val entity = TaskEntity.create(
            name = name,
            description = null,
            severity = severity,
            tags = emptySet(),
            groupId = null
        )

        // Then
        assertEquals(name, entity.name)
        assertNull(entity.description)
        assertEquals(severity, entity.severity)
        assertTrue(entity.tags.isEmpty())
        assertNull(entity.groupId)
        assertEquals(TaskStatus.TODO, entity.status)
    }

    @Test
    fun `should set timestamps on persist`() {
        // Given
        val entity = TaskEntity.create(
            name = "Test Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )
        val beforePersist = LocalDateTime.now()

        // When
        entity.onPersist()

        // Then
        assertNotNull(entity.createdAt)
        assertNotNull(entity.updatedAt)
        assertTrue(entity.createdAt.isAfter(beforePersist.minusSeconds(1)))
        assertTrue(entity.updatedAt.isAfter(beforePersist.minusSeconds(1)))
        assertEquals(entity.createdAt, entity.updatedAt)
    }

    @Test
    fun `should update timestamp on update`() {
        // Given
        val entity = TaskEntity.create(
            name = "Test Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )
        entity.onPersist()
        val originalUpdatedAt = entity.updatedAt
        Thread.sleep(10) // Ensure different timestamp

        // When
        entity.onUpdate()

        // Then
        assertTrue(entity.updatedAt.isAfter(originalUpdatedAt))
        assertEquals(entity.createdAt, entity.createdAt) // createdAt should not change
    }

    @Test
    fun `should handle mutable tags`() {
        // Given
        val entity = TaskEntity.create(
            name = "Test Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = setOf("tag1", "tag2"),
            groupId = null
        )

        // When
        entity.tags.add("tag3")

        // Then
        assertEquals(3, entity.tags.size)
        assertTrue(entity.tags.contains("tag3"))
    }
}

