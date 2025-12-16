package de.inovex.persistencelayer.task.repository

import de.inovex.persistencelayer.task.TaskSeverity
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional
import jakarta.persistence.EntityManager
import java.time.LocalDateTime

@SpringBootTest
@Transactional
@TestPropertySource(properties = [
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.url=jdbc:h2:mem:testdb"
])
class TaskJpaRepositoryTest {

    @Autowired
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var jpaRepository: TaskJpaRepository

    @BeforeEach
    fun setUp() {
        jpaRepository.deleteAll()
    }

    @Test
    fun `should save and find task by id`() {
        // Given
        val entity = TaskEntity.create(
            name = "Test Task",
            description = "Test Description",
            severity = TaskSeverity.HIGH,
            tags = setOf("test", "important"),
            groupId = "work"
        )

        // When
        val saved = jpaRepository.save(entity)
        entityManager.flush()
        entityManager.clear()
        val found = jpaRepository.findById(saved.id)

        // Then
        assertTrue(found.isPresent)
        val task = found.get()
        assertEquals(saved.id, task.id)
        assertEquals("Test Task", task.name)
        assertEquals("Test Description", task.description)
        assertEquals(TaskSeverity.HIGH, task.severity)
        assertEquals(setOf("test", "important"), task.tags)
        assertEquals("work", task.groupId)
        assertEquals(TaskStatus.TODO, task.status)
    }

    @Test
    fun `should find all tasks when groupId is null`() {
        // Given
        jpaRepository.save(
            TaskEntity.create(
                name = "Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        jpaRepository.save(
            TaskEntity.create(
                name = "Task 2",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "personal"
            )
        )
        entityManager.flush()
        entityManager.clear()

        // When
        val allTasks = jpaRepository.findAllByGroupId(null)

        // Then
        assertEquals(2, allTasks.size)
    }

    @Test
    fun `should filter tasks by groupId`() {
        // Given
        jpaRepository.save(
            TaskEntity.create(
                name = "Work Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        jpaRepository.save(
            TaskEntity.create(
                name = "Work Task 2",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "work"
            )
        )
        jpaRepository.save(
            TaskEntity.create(
                name = "Personal Task",
                description = null,
                severity = TaskSeverity.LOW,
                tags = emptySet(),
                groupId = "personal"
            )
        )
        entityManager.flush()
        entityManager.clear()

        // When
        val workTasks = jpaRepository.findAllByGroupId("work")

        // Then
        assertEquals(2, workTasks.size)
        assertTrue(workTasks.all { it.groupId == "work" })
    }

    @Test
    fun `should return tasks sorted by createdAt descending`() {
        // Given
        val task1 = TaskEntity.create(
            name = "First Task",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = emptySet(),
            groupId = null
        )
        task1.createdAt = LocalDateTime.now().minusDays(1)
        jpaRepository.save(task1)

        Thread.sleep(10)

        val task2 = TaskEntity.create(
            name = "Second Task",
            description = null,
            severity = TaskSeverity.HIGH,
            tags = emptySet(),
            groupId = null
        )
        jpaRepository.save(task2)
        entityManager.flush()
        entityManager.clear()

        // When
        val allTasks = jpaRepository.findAllByGroupId(null)

        // Then
        assertEquals(2, allTasks.size)
        assertEquals("Second Task", allTasks[0].name) // Most recent first
        assertEquals("First Task", allTasks[1].name)
        assertTrue(allTasks[0].createdAt.isAfter(allTasks[1].createdAt))
    }

    @Test
    fun `should count all tasks when groupId is null`() {
        // Given
        jpaRepository.save(
            TaskEntity.create(
                name = "Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        jpaRepository.save(
            TaskEntity.create(
                name = "Task 2",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "personal"
            )
        )
        entityManager.flush()

        // When
        val count = jpaRepository.countByGroupId(null)

        // Then
        assertEquals(2L, count)
    }

    @Test
    fun `should count tasks filtered by groupId`() {
        // Given
        jpaRepository.save(
            TaskEntity.create(
                name = "Work Task 1",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        jpaRepository.save(
            TaskEntity.create(
                name = "Work Task 2",
                description = null,
                severity = TaskSeverity.HIGH,
                tags = emptySet(),
                groupId = "work"
            )
        )
        jpaRepository.save(
            TaskEntity.create(
                name = "Personal Task",
                description = null,
                severity = TaskSeverity.LOW,
                tags = emptySet(),
                groupId = "personal"
            )
        )
        entityManager.flush()

        // When
        val workCount = jpaRepository.countByGroupId("work")
        val personalCount = jpaRepository.countByGroupId("personal")

        // Then
        assertEquals(2L, workCount)
        assertEquals(1L, personalCount)
    }

    @Test
    fun `should check if task exists by groupId`() {
        // Given
        jpaRepository.save(
            TaskEntity.create(
                name = "Work Task",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = "work"
            )
        )
        entityManager.flush()

        // When & Then
        assertTrue(jpaRepository.existsByGroupId("work"))
        assertFalse(jpaRepository.existsByGroupId("personal"))
    }

    @Test
    fun `should delete task by id`() {
        // Given
        val saved = jpaRepository.save(
            TaskEntity.create(
                name = "Task to Delete",
                description = null,
                severity = TaskSeverity.MEDIUM,
                tags = emptySet(),
                groupId = null
            )
        )
        entityManager.flush()

        // When
        jpaRepository.deleteById(saved.id)
        entityManager.flush()
        entityManager.clear()

        // Then
        assertFalse(jpaRepository.existsById(saved.id))
    }

    @Test
    fun `should persist tags in separate table`() {
        // Given
        val entity = TaskEntity.create(
            name = "Task with Tags",
            description = null,
            severity = TaskSeverity.MEDIUM,
            tags = setOf("tag1", "tag2", "tag3"),
            groupId = null
        )

        // When
        val saved = jpaRepository.save(entity)
        entityManager.flush()
        entityManager.clear()
        val found = jpaRepository.findById(saved.id)

        // Then
        assertTrue(found.isPresent)
        assertEquals(3, found.get().tags.size)
        assertTrue(found.get().tags.containsAll(setOf("tag1", "tag2", "tag3")))
    }

    @Test
    fun `should update task`() {
        // Given
        val saved = jpaRepository.save(
            TaskEntity.create(
                name = "Original Name",
                description = "Original Description",
                severity = TaskSeverity.LOW,
                tags = setOf("tag1"),
                groupId = "work"
            )
        )
        entityManager.flush()
        entityManager.clear()

        // When
        val toUpdate = jpaRepository.findById(saved.id).get()
        toUpdate.name = "Updated Name"
        toUpdate.description = "Updated Description"
        toUpdate.severity = TaskSeverity.HIGH
        toUpdate.tags = setOf("tag1", "tag2").toMutableSet()
        toUpdate.status = TaskStatus.IN_PROGRESS
        val updated = jpaRepository.save(toUpdate)
        entityManager.flush()
        entityManager.clear()

        // Then
        val found = jpaRepository.findById(updated.id).get()
        assertEquals("Updated Name", found.name)
        assertEquals("Updated Description", found.description)
        assertEquals(TaskSeverity.HIGH, found.severity)
        assertEquals(setOf("tag1", "tag2"), found.tags)
        assertEquals(TaskStatus.IN_PROGRESS, found.status)
    }
}

