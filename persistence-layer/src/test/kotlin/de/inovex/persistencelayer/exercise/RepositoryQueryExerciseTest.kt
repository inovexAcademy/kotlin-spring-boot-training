package de.inovex.persistencelayer.exercise

import de.inovex.persistencelayer.repository.TaskRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.assertTrue

/**
 * Tests for Exercise 3.2: Complex Repository Queries
 * 
 * Run with: ./gradlew test --tests "*RepositoryQueryExerciseTest*"
 * 
 * Note: These tests use the sample data from schema.sql
 */
@SpringBootTest
class RepositoryQueryExerciseTest {

    @Autowired
    lateinit var taskRepository: TaskRepository

    // =========================================================================
    // Exercise 3.2a: Find Overdue Tasks
    // =========================================================================

    @Test
    fun `findOverdueTasks should return tasks with past due dates`() = runBlocking {
        val now = Instant.now()
        val overdueTasks = taskRepository.findOverdueTasks(now).toList()
        
        // The sample data has one overdue task (Buy groceries)
        assertTrue(overdueTasks.isNotEmpty(), "Should find at least one overdue task")
        
        // Verify all returned tasks are actually overdue
        overdueTasks.forEach { task ->
            assertTrue(task.dueDate != null, "Overdue task should have due date")
            assertTrue(task.dueDate!! < now, "Due date should be in the past")
            assertTrue(task.status !in listOf("DONE", "CANCELLED"), "Should not include terminal statuses")
        }
    }

    // =========================================================================
    // Exercise 3.2b: Pagination
    // =========================================================================

    @Test
    fun `findByPriorityWithPagination should limit results`() = runBlocking {
        val tasks = taskRepository.findByPriorityWithPagination("MEDIUM", limit = 1, offset = 0).toList()
        
        assertTrue(tasks.size <= 1, "Should return at most 1 task")
    }

    @Test
    fun `findByPriorityWithPagination should skip with offset`() = runBlocking {
        val firstPage = taskRepository.findByPriorityWithPagination("MEDIUM", limit = 1, offset = 0).toList()
        val secondPage = taskRepository.findByPriorityWithPagination("MEDIUM", limit = 1, offset = 1).toList()
        
        if (firstPage.isNotEmpty() && secondPage.isNotEmpty()) {
            assertTrue(firstPage[0].id != secondPage[0].id, "Different pages should have different tasks")
        }
    }

    // =========================================================================
    // Exercise 3.2c: Date Range Query
    // =========================================================================

    @Test
    fun `findTasksDueBetween should find tasks in date range`() = runBlocking {
        val start = Instant.now().minus(7, ChronoUnit.DAYS)
        val end = Instant.now().plus(7, ChronoUnit.DAYS)
        
        val tasks = taskRepository.findTasksDueBetween(start, end).toList()
        
        // Verify all tasks are within the range
        tasks.forEach { task ->
            assertTrue(task.dueDate != null, "Task should have due date")
            assertTrue(task.dueDate!! >= start, "Due date should be after start")
            assertTrue(task.dueDate!! <= end, "Due date should be before end")
        }
    }
}

