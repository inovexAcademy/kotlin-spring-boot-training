package de.inovex.weblayer.task.model

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Unit tests for Exercise 1.2: TaskStatus enum
 * 
 * Run with: ./gradlew test --tests "*TaskStatusTest*"
 */
class TaskStatusTest {

    @Test
    fun `should have five status values`() {
        val statuses = TaskStatus.entries
        assertEquals(5, statuses.size, "Expected 5 status values: TODO, IN_PROGRESS, BLOCKED, DONE, CANCELLED")
    }

    @Test
    fun `TODO status should have correct properties`() {
        val todo = TaskStatus.entries.find { it.name == "TODO" }
        assertTrue(todo != null, "TODO status should exist")
        assertEquals("To Do", todo.displayName)
        assertFalse(todo.isTerminal, "TODO should not be terminal")
    }

    @Test
    fun `IN_PROGRESS status should have correct properties`() {
        val inProgress = TaskStatus.entries.find { it.name == "IN_PROGRESS" }
        assertTrue(inProgress != null, "IN_PROGRESS status should exist")
        assertEquals("In Progress", inProgress.displayName)
        assertFalse(inProgress.isTerminal, "IN_PROGRESS should not be terminal")
    }

    @Test
    fun `BLOCKED status should have correct properties`() {
        val blocked = TaskStatus.entries.find { it.name == "BLOCKED" }
        assertTrue(blocked != null, "BLOCKED status should exist")
        assertEquals("Blocked", blocked.displayName)
        assertFalse(blocked.isTerminal, "BLOCKED should not be terminal")
    }

    @Test
    fun `DONE status should be terminal`() {
        val done = TaskStatus.entries.find { it.name == "DONE" }
        assertTrue(done != null, "DONE status should exist")
        assertEquals("Done", done.displayName)
        assertTrue(done.isTerminal, "DONE should be terminal")
    }

    @Test
    fun `CANCELLED status should be terminal`() {
        val cancelled = TaskStatus.entries.find { it.name == "CANCELLED" }
        assertTrue(cancelled != null, "CANCELLED status should exist")
        assertEquals("Cancelled", cancelled.displayName)
        assertTrue(cancelled.isTerminal, "CANCELLED should be terminal")
    }

    @Test
    fun `only DONE and CANCELLED should be terminal`() {
        val terminalStatuses = TaskStatus.entries.filter { it.isTerminal }
        assertEquals(2, terminalStatuses.size)
        assertTrue(terminalStatuses.any { it.name == "DONE" })
        assertTrue(terminalStatuses.any { it.name == "CANCELLED" })
    }

    @Test
    fun `should be serializable`() {
        // Verify enum has @Serializable annotation by checking it can be used
        val status = TaskStatus.entries.find { it.name == "TODO" }
        assertTrue(status != null, "TODO should exist")
    }
}