package de.inovex.persistencelayer.task.repository

import de.inovex.persistencelayer.task.TaskSeverity
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@SpringBootTest
@Transactional
@TestPropertySource(properties = [
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.url=jdbc:h2:mem:testdb"
])
class TaskRepositoryImplTest {

    @Autowired
    private lateinit var taskRepository: TaskRepository

    @Autowired
    private lateinit var jpaRepository: TaskJpaRepository

    @BeforeEach
    fun setUp() {
        jpaRepository.deleteAll()
    }

    @Test
    fun `should save new task and return domain model`() {
        // Given
        val task = Task.create(
            id = 0L,
            name = "New Task",
            description = "New Description",
            severity = TaskSeverity.HIGH,
            tags = setOf("test", "important"),
            groupId = "work"
        )

        // When
        val saved = taskRepository.save(task)

        // Then
        assertNotEquals(0L, saved.id)
        assertEquals("New Task", saved.name)
        assertEquals("New Description", saved.description)
        assertEquals(TaskSeverity.HIGH, saved.severity)
        assertEquals(setOf("test", "important"), saved.tags)
        assertEquals("work", saved.groupId)
        assertEquals(TaskStatus.TODO, saved.status)
        assertNotNull(saved.createdAt)
        assertNotNull(saved.updatedAt)
    }

    @Test
    fun `should update existing task`() {
        // Given
        val original = taskRepository.save(
            Task.create(
                id = 0L,
                name = "Original Task",
                description = "Original Description",
                severity = TaskSeverity.MEDIUM,
                tags = setOf("tag1"),
                groupId = "work"
            )
        )
        val originalUpdatedAt = original.updatedAt
        Thread.sleep(10) // Ensure different timestamp

        val updatedTask = original.copy(
            name = "Updated Task",
            description = "Updated Description",
            severity = TaskSeverity.HIGH,
            tags = setOf("tag1", "tag2"),
            status = TaskStatus.IN_PROGRESS
        )

        // When
        val result = taskRepository.save(updatedTask)

        // Then
        assertEquals(original.id, result.id)
        assertEquals("Updated Task", result.name)
        assertEquals("Updated Description", result.description)
        assertEquals(TaskSeverity.HIGH, result.severity)
        assertEquals(setOf("tag1", "tag2"), result.tags)
        assertEquals(TaskStatus.IN_PROGRESS, result.status)
        assertTrue(result.updatedAt.isAfter(originalUpdatedAt))
    }

    @Test
    fun `should throw exception when updating non-existent task`() {
        // Given
        val nonExistentTask = Task.create(
            id = 999L,
            name = "Non-existent Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        // When & Then
        assertThrows(IllegalArgumentException::class.java) {
            taskRepository.save(nonExistentTask)
        }
    }

    @Test
    fun `should find task by id when exists`() {
        // Given
        val saved = taskRepository.save(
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
        val found = taskRepository.findById(saved.id)

        // Then
        assertNotNull(found)
        assertEquals(saved.id, found?.id)
        assertEquals("Test Task", found?.name)
        assertEquals("Test Description", found?.description)
    }

    @Test
    fun `should return null when task not found`() {
        // When
        val found = taskRepository.findById(999L)

        // Then
        assertNull(found)
    }

    @Test
    fun `should find all tasks when groupId is null`() {
        // Given
        taskRepository.save(
            Task.create(
                id = 0L,
                name = "Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        taskRepository.save(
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
        val allTasks = taskRepository.findAll(null)

        // Then
        assertEquals(2, allTasks.size)
    }

    @Test
    fun `should filter tasks by groupId`() {
        // Given
        taskRepository.save(
            Task.create(
                id = 0L,
                name = "Work Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        taskRepository.save(
            Task.create(
                id = 0L,
                name = "Work Task 2",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "work"
            )
        )
        taskRepository.save(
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
        val workTasks = taskRepository.findAll("work")

        // Then
        assertEquals(2, workTasks.size)
        assertTrue(workTasks.all { it.groupId == "work" })
    }

    @Test
    fun `should return tasks sorted by createdAt descending`() {
        // Given
        val task1 = Task.create(
            id = 0L,
            name = "First Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )
        val saved1 = taskRepository.save(task1)
        Thread.sleep(10)

        val task2 = Task.create(
            id = 0L,
            name = "Second Task",
            description = null,
            severity = TaskSeverity.HIGH,
            tags = emptySet(),
            groupId = null
        )
        val saved2 = taskRepository.save(task2)

        // When
        val allTasks = taskRepository.findAll(null)

        // Then
        assertEquals(2, allTasks.size)
        assertEquals("Second Task", allTasks[0].name) // Most recent first
        assertEquals("First Task", allTasks[1].name)
        assertTrue(allTasks[0].createdAt.isAfter(allTasks[1].createdAt))
    }

    @Test
    fun `should delete task by id when exists`() {
        // Given
        val saved = taskRepository.save(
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
        val deleted = taskRepository.deleteById(saved.id)

        // Then
        assertTrue(deleted)
        assertNull(taskRepository.findById(saved.id))
    }

    @Test
    fun `should return false when deleting non-existent task`() {
        // When
        val deleted = taskRepository.deleteById(999L)

        // Then
        assertFalse(deleted)
    }

    @Test
    fun `should check if task exists by id`() {
        // Given
        val saved = taskRepository.save(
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
        assertTrue(taskRepository.existsById(saved.id))
        assertFalse(taskRepository.existsById(999L))
    }

    @Test
    fun `should count all tasks when groupId is null`() {
        // Given
        taskRepository.save(
            Task.create(
                id = 0L,
                name = "Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        taskRepository.save(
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
        val count = taskRepository.count(null)

        // Then
        assertEquals(2L, count)
    }

    @Test
    fun `should count tasks filtered by groupId`() {
        // Given
        taskRepository.save(
            Task.create(
                id = 0L,
                name = "Work Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        taskRepository.save(
            Task.create(
                id = 0L,
                name = "Work Task 2",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "work"
            )
        )
        taskRepository.save(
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
        val workCount = taskRepository.count("work")
        val personalCount = taskRepository.count("personal")

        // Then
        assertEquals(2L, workCount)
        assertEquals(1L, personalCount)
    }

    @Test
    fun `should convert entity to domain model correctly`() {
        // Given
        val task = Task.create(
            id = 0L,
            name = "Test Task",
            description = "Test Description",
            severity = TaskSeverity.HIGH,
            tags = setOf("tag1", "tag2"),
            groupId = "work"
        )

        // When
        val saved = taskRepository.save(task)
        val found = taskRepository.findById(saved.id)

        // Then
        assertNotNull(found)
        assertEquals(saved.id, found?.id)
        assertEquals(saved.name, found?.name)
        assertEquals(saved.description, found?.description)
        assertEquals(saved.severity, found?.severity)
        assertEquals(saved.tags, found?.tags)
        assertEquals(saved.groupId, found?.groupId)
        assertEquals(saved.status, found?.status)
    }

    @Test
    fun `should handle empty tags`() {
        // Given
        val task = Task.create(
            id = 0L,
            name = "Task without Tags",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )

        // When
        val saved = taskRepository.save(task)
        val found = taskRepository.findById(saved.id)

        // Then
        assertNotNull(found)
        assertTrue(found?.tags?.isEmpty() ?: false)
    }

    @Test
    fun `should handle null description and groupId`() {
        // Given
        val task = Task.create(
            id = 0L,
            name = "Minimal Task",
            description = null,
            severity = TaskSeverity.LOW,
            tags = emptySet(),
            groupId = null
        )

        // When
        val saved = taskRepository.save(task)
        val found = taskRepository.findById(saved.id)

        // Then
        assertNotNull(found)
        assertNull(found?.description)
        assertNull(found?.groupId)
    }
}

