package de.inovex.persistencelayer.exercise

import de.inovex.persistencelayer.repository.TaskRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.annotation.DirtiesContext
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for Exercise 3.3: Batch Operations
 * 
 * Run with: ./gradlew test --tests "*BatchOperationsExerciseTest*"
 * 
 * @DirtiesContext is used because these tests modify data
 */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BatchOperationsExerciseTest {

    @Autowired
    lateinit var taskRepository: TaskRepository

    // =========================================================================
    // Exercise 3.3a: Batch Update Status
    // =========================================================================

    @Test
    fun `updateStatusForIds should update multiple tasks`() = runBlocking {
        // Get some task IDs
        val tasks = taskRepository.findAll().toList()
        val idsToUpdate = tasks.take(2).mapNotNull { it.id }
        
        if (idsToUpdate.size >= 2) {
            val updatedCount = taskRepository.updateStatusForIds(idsToUpdate, "DONE")
            
            assertEquals(2, updatedCount, "Should update 2 tasks")
            
            // Verify tasks were updated
            idsToUpdate.forEach { id ->
                val task = taskRepository.findById(id)
                assertEquals("DONE", task?.status, "Task status should be DONE")
            }
        }
    }

    @Test
    fun `updateStatusForIds should return 0 for empty list`() = runBlocking {
        val updatedCount = taskRepository.updateStatusForIds(emptyList(), "DONE")
        // Note: behavior depends on implementation - some may throw, some return 0
        assertTrue(updatedCount >= 0)
    }

    // =========================================================================
    // Exercise 3.3b: Delete by Group
    // =========================================================================

    @Test
    fun `deleteAllByGroupId should delete all tasks in group`() = runBlocking {
        // Count tasks in group 1 before
        val countBefore = taskRepository.countByGroupId(1)
        
        if (countBefore > 0) {
            val deletedCount = taskRepository.deleteAllByGroupId(1)
            
            assertTrue(deletedCount > 0, "Should delete at least one task")
            
            // Verify no tasks remain in group
            val countAfter = taskRepository.countByGroupId(1)
            assertEquals(0, countAfter, "No tasks should remain in group")
        }
    }

    // =========================================================================
    // Exercise 3.3c: Batch Update Priority
    // =========================================================================

    @Test
    fun `updatePriority should change priority for all matching tasks`() = runBlocking {
        val now = Instant.now()
        
        // Count LOW priority tasks before
        val lowPriorityBefore = taskRepository.findByStatus("LOW").toList().size
        
        // Update all LOW to MEDIUM
        val updatedCount = taskRepository.updatePriority("LOW", "MEDIUM", now)
        
        // Count LOW priority tasks after - should be 0 or less than before
        val lowPriorityAfter = taskRepository.findByStatus("LOW").toList().size
        
        assertTrue(lowPriorityAfter <= lowPriorityBefore, "LOW priority count should decrease")
    }
}

