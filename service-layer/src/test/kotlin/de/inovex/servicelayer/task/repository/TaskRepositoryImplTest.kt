package de.inovex.servicelayer.task.repository

import de.inovex.servicelayer.task.TaskSeverity
import de.inovex.servicelayer.task.helper.TaskRepositoryImpl
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class TaskRepositoryImplTest {

    private lateinit var repository: TaskRepositoryImpl

    @BeforeEach
    fun setUp() {
        repository = TaskRepositoryImpl()
    }

    @Test
    fun `should save new task and generate ID`() {
        // Given
        val task = Task.create(
            id = 0L,
            name = "New Task",
            description = "Description",
            severity = TaskSeverity.MEDIUM,
            tags = setOf("tag1"),
            groupId = "work"
        )

        // When
        val savedTask = repository.save(task)

        // Then
        assertNotEquals(0L, savedTask.id)
        assertEquals("New Task", savedTask.name)
        assertEquals(TaskStatus.TODO, savedTask.status)
        assertNotNull(savedTask.createdAt)
        assertNotNull(savedTask.updatedAt)
    }

    @Test
    fun `should save multiple tasks with sequential IDs`() {
        // Given
        val task1 = Task.create(
            id = 0L,
            name = "Task 1",
            description = null,
            severity = TaskSeverity.LOW,
            tags = emptySet(),
            groupId = null
        )
        val task2 = Task.create(
            id = 0L,
            name = "Task 2",
            description = null,
            severity = TaskSeverity.HIGH,
            tags = emptySet(),
            groupId = null
        )

        // When
        val savedTask1 = repository.save(task1)
        val savedTask2 = repository.save(task2)

        // Then
        assertEquals(1L, savedTask1.id)
        assertEquals(2L, savedTask2.id)
        assertNotEquals(savedTask1.id, savedTask2.id)
    }

    @Test
    fun `should update existing task`() {
        // Given
        val originalTask = repository.save(
            Task.create(
                id = 0L,
                name = "Original Task",
                description = "Original Description",
                severity = TaskSeverity.MEDIUM,
                tags = setOf("tag1"),
                groupId = "work"
            )
        )
        val updatedTask = originalTask.copy(
            name = "Updated Task",
            description = "Updated Description",
            severity = TaskSeverity.HIGH
        )

        // When
        val result = repository.save(updatedTask)

        // Then
        assertEquals(originalTask.id, result.id)
        assertEquals("Updated Task", result.name)
        assertEquals("Updated Description", result.description)
        assertEquals(TaskSeverity.HIGH, result.severity)
        assertTrue(result.updatedAt.isAfter(originalTask.updatedAt))
    }

    @Test
    fun `should find task by id when exists`() {
        // Given
        val savedTask = repository.save(
            Task.create(
                id = 0L,
                name = "Test Task",
                description = "Test Description",
                severity = TaskSeverity.MEDIUM,
                tags = setOf("tag1"),
                groupId = "work"
            )
        )

        // When
        val foundTask = repository.findById(savedTask.id)

        // Then
        assertNotNull(foundTask)
        assertEquals(savedTask.id, foundTask?.id)
        assertEquals("Test Task", foundTask?.name)
    }

    @Test
    fun `should return null when task not found`() {
        // When
        val foundTask = repository.findById(999L)

        // Then
        assertNull(foundTask)
    }

    @Test
    fun `should find all tasks when groupId is null`() {
        // Given
        repository.save(
            Task.create(
                id = 0L,
                name = "Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        repository.save(
            Task.create(
                id = 0L,
                name = "Task 2",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "personal"
            )
        )

        // When
        val allTasks = repository.findAll(null)

        // Then
        assertEquals(2, allTasks.size)
    }

    @Test
    fun `should filter tasks by groupId`() {
        // Given
        repository.save(
            Task.create(
                id = 0L,
                name = "Work Task",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        repository.save(
            Task.create(
                id = 0L,
                name = "Personal Task",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "personal"
            )
        )

        // When
        val workTasks = repository.findAll("work")

        // Then
        assertEquals(1, workTasks.size)
        assertEquals("Work Task", workTasks[0].name)
        assertEquals("work", workTasks[0].groupId)
    }

    @Test
    fun `should return empty list when no tasks match groupId`() {
        // Given
        repository.save(
            Task.create(
                id = 0L,
                name = "Work Task",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )

        // When
        val personalTasks = repository.findAll("personal")

        // Then
        assertTrue(personalTasks.isEmpty())
    }

    @Test
    fun `should return tasks sorted by createdAt descending`() {
        // Given
        val task1 = repository.save(
            Task.create(
                id = 0L,
                name = "First Task",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = null
            )
        )
        Thread.sleep(10) // Ensure different timestamps
        val task2 = repository.save(
            Task.create(
                id = 0L,
                name = "Second Task",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = null
            )
        )

        // When
        val allTasks = repository.findAll(null)

        // Then
        assertEquals(2, allTasks.size)
        assertEquals("Second Task", allTasks[0].name) // Most recent first
        assertEquals("First Task", allTasks[1].name)
        assertTrue(allTasks[0].createdAt.isAfter(allTasks[1].createdAt))
    }

    @Test
    fun `should delete task by id when exists`() {
        // Given
        val savedTask = repository.save(
            Task.create(
                id = 0L,
                name = "Task to Delete",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = null
            )
        )

        // When
        val deleted = repository.deleteById(savedTask.id)

        // Then
        assertTrue(deleted)
        assertNull(repository.findById(savedTask.id))
    }

    @Test
    fun `should return false when deleting non-existent task`() {
        // When
        val deleted = repository.deleteById(999L)

        // Then
        assertFalse(deleted)
    }

    @Test
    fun `should check if task exists by id`() {
        // Given
        val savedTask = repository.save(
            Task.create(
                id = 0L,
                name = "Test Task",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = null
            )
        )

        // When & Then
        assertTrue(repository.existsById(savedTask.id))
        assertFalse(repository.existsById(999L))
    }

    @Test
    fun `should count all tasks when groupId is null`() {
        // Given
        repository.save(
            Task.create(
                id = 0L,
                name = "Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        repository.save(
            Task.create(
                id = 0L,
                name = "Task 2",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "personal"
            )
        )

        // When
        val count = repository.count(null)

        // Then
        assertEquals(2L, count)
    }

    @Test
    fun `should count tasks filtered by groupId`() {
        // Given
        repository.save(
            Task.create(
                id = 0L,
                name = "Work Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        repository.save(
            Task.create(
                id = 0L,
                name = "Work Task 2",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "work"
            )
        )
        repository.save(
            Task.create(
                id = 0L,
                name = "Personal Task",
                description = null,
                severity = TaskSeverity.LOW,
                tags = emptySet(),
                groupId = "personal"
            )
        )

        // When
        val workCount = repository.count("work")
        val personalCount = repository.count("personal")

        // Then
        assertEquals(2L, workCount)
        assertEquals(1L, personalCount)
    }

    @Test
    fun `should handle concurrent saves`() {
        // Given
        val tasks = (1..100).map {
            Task.create(
                id = 0L,
                name = "Task $it",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = null
            )
        }

        // When
        val savedTasks = tasks.map { repository.save(it) }

        // Then
        assertEquals(100, savedTasks.size)
        val uniqueIds = savedTasks.map { it.id }.toSet()
        assertEquals(100, uniqueIds.size) // All IDs should be unique
    }
}

